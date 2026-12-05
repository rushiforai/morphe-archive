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
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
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
            Object anchor = field(chatView, "v4");
            if (!(anchor instanceof View)) return;
            View drawer = (View) anchor;
            if (!(drawer.getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) drawer.getParent();
            View button = parent.findViewWithTag(TAG);
            Object presenter = field(chatView, "H1");
            String key = presenter == null ? "" : prefix((String) presenter.getClass().getMethod("e2").invoke(presenter));
            if (key.isEmpty() || drawer.getVisibility() != View.VISIBLE) {
                if (button != null) parent.removeView(button);
                return;
            }
            Context context = drawer.getContext();
            if (button == null) {
                button = (View) Class.forName("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton")
                    .getConstructor(Context.class, android.util.AttributeSet.class).newInstance(context, null);
                int icon = context.getResources().getIdentifier("zds_ic_mic_line_24", "drawable", context.getPackageName());
                if (icon == 0) return;
                button.getClass().getMethod("setIconDrawable", Drawable.class).invoke(button, context.getDrawable(icon));
                button.setTag(TAG);
                button.setContentDescription("Bản ghi cuộc gọi");
                parent.addView(button, parent.indexOfChild(drawer));
            }
            button.setOnClickListener(view -> {
                Activity activity = ZaloEnv.activityOf(view.getContext());
                if (activity != null && !activity.isFinishing()) open(activity, key);
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "Cannot attach recording library", failure);
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).get(owner);
    }

    private static final class Recording {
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
                .compile("_(in|out)_\\d{8}_\\d{6}(?: \\(\\d+\\))?\\.(?:m4a|wav)$", java.util.regex.Pattern.CASE_INSENSITIVE)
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
            + "(?:_-?\\d+|-legacy-\\d+)?(?: \\(\\d+\\))?\\.(?:m4a|wav|mp4)$",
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
                Object manager = Class.forName("s76", false, loader).getMethod("a").invoke(null);
                Object rows = manager.getClass().getMethod("m").invoke(manager);
                if (rows instanceof List<?>) for (Object row : (List<?>) rows) {
                    if (row == null || !"r24".equals(row.getClass().getName())) continue;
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
                    Class<?> profiles = Class.forName("huj", false, loader);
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
        CallerNames callers = key.isEmpty() ? new CallerNames(context) : null;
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
        java.io.File[] privateFiles = RecordingSaver.privateDirectory(context).listFiles(
            (dir, name) -> name.startsWith(key) && (name.endsWith(".m4a") || name.endsWith(".wav") || name.endsWith(".mp4")));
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

    private static void show(Activity activity, String key, List<Recording> rows, DirectionFilter initialFilter,
            Runnable onDockNavigation) {
        try {
            boolean dark = (activity.getResources().getConfiguration().uiMode & 0x30) == 0x20;
            int text = dark ? 0xFFE8EFFA : 0xFF14243C;
            int muted = dark ? 0xFFAABAD1 : 0xFF526782;
            int cardColor = dark ? 0xFF273448 : 0xFFF1F6FE;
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
            List<View> cards = new ArrayList<>();
            DirectionFilter[] currentFilter = {initialFilter};
            InlinePlayback playback = new InlinePlayback(activity);
            page.setOnDismissListener(dialog -> playback.close());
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
            int headerColor = fullScreen ? ZaloUi.foldHeaderColor(activity, dark) : ZaloUi.brandingColor(activity);
            header.setBackgroundColor(headerColor);
            int controlSize = dp(activity, 48);
            int avatarSize = 58;
            header.setMinimumHeight(controlSize);
            int leftControlInset = dp(activity, 10);
            int rightControlInset = dp(activity, 16);
            TextView title = ZaloUi.text(activity, "", dark);
            title.setText("Danh sách ghi âm");
            title.setTextColor(0xFFFFFFFF);
            title.setTextSize(16);
            if (fullScreen) {
                View avatar = HeaderAvatarGif.createSettingsAvatar(activity, dp(activity, 44));
                if (avatar != null) {
                    LinearLayout.LayoutParams avatarPlacement = new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44));
                    avatarPlacement.setMarginEnd(dp(activity, 10));
                    header.addView(avatar, avatarPlacement);
                }
                title.setTypeface(app.template.extension.zalo.appearance.CustomFont.forMessageModule(activity,
                    android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)));
                title.setSingleLine(true);
                title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            }
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            ImageButton share = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            share.setImageDrawable(recordingIcon(activity, "zds_ic_share_solid_24", android.R.drawable.ic_menu_share));
            share.setImageTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
            share.setContentDescription("Chia sẻ toàn bộ bản ghi");
            share.setEnabled(!rows.isEmpty());

            header.setPaddingRelative(dp(activity, 16), 0, rightControlInset, 0);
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
            }
            header.addView(share, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
            int headerHeight = dp(activity, 48);
            RecordingHeader libraryHeader = fullScreen ? new RecordingHeader(header, headerColor) : null;
            View headerRow = libraryHeader == null ? header : libraryHeader;
            panel.addView(headerRow, new LinearLayout.LayoutParams(-1, fullScreen ? headerHeight : -2));

            TextView count = ZaloUi.text(activity, "", dark);
            count.setTextColor(muted);
            count.setGravity(android.view.Gravity.CENTER_VERTICAL);
            count.setPaddingRelative(0, 0, dp(activity, 8), 0);
            LinearLayout summary = new LinearLayout(activity);
            summary.setGravity(android.view.Gravity.CENTER_VERTICAL);
            summary.setMinimumHeight(dp(activity, 48));
            summary.addView(count, new LinearLayout.LayoutParams(0, -2, 1));
            android.widget.EditText nameSearch = new android.widget.EditText(activity);
            nameSearch.setSingleLine();
            nameSearch.setHint("Tìm tên người gọi");
            nameSearch.setTextColor(text);
            nameSearch.setHintTextColor(muted);
            nameSearch.setTextSize(14);
            nameSearch.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
            nameSearch.setVisibility(View.GONE);
            ImageButton search = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            search.setImageDrawable(recordingIcon(activity, "zds_ic_search_line_24", android.R.drawable.ic_menu_search));
            search.setColorFilter(muted);
            search.setContentDescription("Tìm theo tên người gọi");
            if (fullScreen) {
                summary.addView(nameSearch, new LinearLayout.LayoutParams(0, -2, 1));
                LinearLayout.LayoutParams searchPlacement = new LinearLayout.LayoutParams(controlSize, controlSize);
                searchPlacement.setMarginEnd(rightControlInset);
                summary.addView(search, searchPlacement);
            }
            LinearLayout body = new LinearLayout(activity);
            LinearLayout detail = new LinearLayout(activity);
            detail.setOrientation(LinearLayout.VERTICAL);
            detail.setClipChildren(true);
            detail.setClipToPadding(true);
            detail.setBackgroundColor(surfaceColor);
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
            LinearLayout peers = new LinearLayout(activity);
            peers.setOrientation(LinearLayout.VERTICAL);
            peers.setVisibility(View.GONE);
            int initialWidth = dp(activity, activity.getResources().getConfiguration().screenWidthDp);
            LinearLayout.LayoutParams peerColumn = new LinearLayout.LayoutParams(
                FoldMessages.listColumnWidth(body, initialWidth), -1);
            body.addView(peers, peerColumn);
            View divider = new View(activity);
            divider.setBackgroundColor(dark ? 0xFF384658 : 0xFFDFE6EF);
            divider.setVisibility(View.GONE);
            body.addView(divider, new LinearLayout.LayoutParams(dp(activity, 1), -1));
            body.addView(detailColumn, new LinearLayout.LayoutParams(0, -1, 1));
            panel.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
            TextView peerTitle = ZaloUi.text(activity, "", dark);
            peerTitle.setTextColor(0xFFFFFFFF);
            peerTitle.setTextSize(16);
            peerTitle.setTypeface(app.template.extension.zalo.appearance.CustomFont.forMessageModule(activity,
                android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)));
            peerTitle.setSingleLine(true);
            peerTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
            peerTitle.setGravity(android.view.Gravity.CENTER_VERTICAL);
            peerTitle.setPaddingRelative(dp(activity, 16), 0, dp(activity, 12), 0);
            peerTitle.setVisibility(View.GONE);
            LinearLayout peerHeading = new LinearLayout(activity);
            peerHeading.setGravity(android.view.Gravity.CENTER_VERTICAL);
            peerHeading.setBackgroundColor(headerColor);
            peerHeading.setPaddingRelative(dp(activity, 16), 0, rightControlInset, 0);
            android.widget.FrameLayout peerAvatar = new android.widget.FrameLayout(activity);
            peerHeading.addView(peerAvatar, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44)));
            peerTitle.setVisibility(View.VISIBLE);
            peerHeading.addView(peerTitle, new LinearLayout.LayoutParams(0, -1, 1));
            RecordingHeader peerHeader = fullScreen ? new RecordingHeader(peerHeading, headerColor) : null;
            View peerHeaderRow = peerHeader == null ? peerHeading : peerHeader;
            peerHeaderRow.setVisibility(View.GONE);
            detail.addView(peerHeaderRow, new LinearLayout.LayoutParams(-1, headerHeight));
            detail.addView(summary);
            android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
            LinearLayout list = new LinearLayout(activity);
            list.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(list);
            scroll.setClipToPadding(true);
            detail.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
            int red = dark ? 0xFFFFA8AD : 0xFFAA2532;
            LinearLayout actions = new LinearLayout(activity);
            actions.setGravity(android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
            actions.setPadding(0, 0, dp(activity, 16), 0);
            CheckBox selectAll = new CheckBox(activity);
            styleSelectionBox(selectAll, muted, false);
            selectAll.setContentDescription("Chọn tất cả");
            ImageButton trash = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            int trashIcon = activity.getResources().getIdentifier("zds_ic_delete_line_24", "drawable",
                activity.getPackageName());
            trash.setImageResource(trashIcon != 0 ? trashIcon : android.R.drawable.ic_menu_delete);
            trash.setColorFilter(red);
            trash.setContentDescription("Xóa bản ghi đã chọn");
            trash.setVisibility(View.GONE);
            actions.addView(trash, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
            actions.setVisibility(View.GONE);
            LinearLayout.LayoutParams selectAllPlacement = new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48));
            selectAllPlacement.setMarginStart(dp(activity, 22));
            selectAll.setVisibility(View.GONE);
            summary.addView(selectAll, 0, selectAllPlacement);
            ImageButton filter = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            filter.setImageDrawable(recordingIcon(activity, "zds_ic_filter_line_24", android.R.drawable.ic_menu_sort_by_size));
            LinearLayout.LayoutParams filterPlacement = new LinearLayout.LayoutParams(controlSize, controlSize);
            filterPlacement.setMarginStart(leftControlInset);
            summary.addView(filter, 0, filterPlacement);
            summary.addView(actions);

            List<CheckBox> choices = new ArrayList<>();
            List<Button> playButtons = new ArrayList<>();
            java.util.Set<Recording> selected = new java.util.LinkedHashSet<>();
            share.setOnClickListener(view -> shareRecordings(activity,
                actions.getVisibility() == View.VISIBLE ? selected : visibleRows));
            android.view.inputmethod.InputMethodManager keyboard =
                (android.view.inputmethod.InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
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
            java.util.Map<String, LinearLayout> groupedCards = new java.util.LinkedHashMap<>();
            java.util.Map<String, LinearLayout> groupContainers = new java.util.LinkedHashMap<>();
            java.util.Map<String, TextView> groupTitles = new java.util.LinkedHashMap<>();
            java.util.Map<String, TextView> groupCounts = new java.util.HashMap<>();
            java.util.Map<String, LinearLayout> groupHeaders = new java.util.LinkedHashMap<>();
            String[] expandedGroup = {null};
            List<TextView> rowNumbers = new ArrayList<>();
            List<TextView> rowTimes = new ArrayList<>();
            for (int index = 0; index < rows.size(); index++) {
                Recording row = rows.get(index);
                conversations.putIfAbsent(peerKey(row), row);
                LinearLayout card = new LinearLayout(activity);
                card.setGravity(android.view.Gravity.CENTER_VERTICAL);
                card.setBackgroundResource(selectableBackground(activity));
                card.setPadding(dp(activity, 10), dp(activity, fullScreen ? 0 : 7), dp(activity, 4), dp(activity, fullScreen ? 0 : 7));
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
                cardParams.setMargins(dp(activity, 12), 0, dp(activity, 12), 0);
                if (fullScreen) {
                    String groupId = peerKey(row);
                    LinearLayout group = groupContainers.get(groupId);
                    if (group == null) {
                        group = new LinearLayout(activity);
                        group.setOrientation(LinearLayout.VERTICAL);
                        list.addView(group, new LinearLayout.LayoutParams(-1, -2));
                        groupContainers.put(groupId, group);
                        TextView groupTitle = ZaloUi.text(activity, "", dark);
                        groupTitle.setTextColor(text);
                        groupTitle.setTextSize(15);

                        groupTitle.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        LinearLayout groupHeader = new LinearLayout(activity);
                        groupHeader.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        groupHeader.setBackgroundResource(selectableBackground(activity));
                        groupHeader.setPaddingRelative(dp(activity, 16), dp(activity, 7), rightControlInset, dp(activity, 7));
                        android.widget.FrameLayout avatar = new android.widget.FrameLayout(activity);
                        int size = dp(activity, avatarSize);
                        LinearLayout.LayoutParams avatarPlacement = new LinearLayout.LayoutParams(size, size);
                        avatarPlacement.setMarginEnd(dp(activity, 12));
                        groupHeader.addView(avatar, avatarPlacement);
                        groupHeader.addView(groupTitle, new LinearLayout.LayoutParams(0, -2, 1));
                        TextView groupCount = ZaloUi.text(activity, "", dark);
                        groupCount.setSingleLine();
                        groupCount.setTextSize(12);
                        groupCount.setTextColor(muted);
                        groupCount.setGravity(android.view.Gravity.CENTER);
                        groupCount.setPaddingRelative(dp(activity, 8), 0, dp(activity, 8), 0);
                        groupCount.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                        android.graphics.drawable.GradientDrawable countBackground =
                            new android.graphics.drawable.GradientDrawable();
                        countBackground.setColor(dark ? 0xFF323D4C : 0xFFEDF3FB);
                        countBackground.setCornerRadius(dp(activity, 8));
                        groupCount.setBackground(countBackground);
                        Drawable mic = recordingIcon(activity, "zds_ic_mic_line_24", android.R.drawable.ic_btn_speak_now).mutate();
                        mic.setTint(muted);
                        mic.setBounds(0, 0, dp(activity, 14), dp(activity, 14));
                        groupCount.setCompoundDrawablesRelative(mic, null, null, null);
                        groupCount.setCompoundDrawablePadding(dp(activity, 4));
                        groupHeader.addView(groupCount, new LinearLayout.LayoutParams(-2, dp(activity, 26)));
                        groupCounts.put(groupId, groupCount);
                        android.widget.ImageView listIcon = new android.widget.ImageView(activity);
                        listIcon.setImageDrawable(recordingIcon(activity, "zds_ic_chevron_down_line_24",
                            android.R.drawable.arrow_down_float));
                        listIcon.setColorFilter(muted);
                        listIcon.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
                        listIcon.setPadding(dp(activity, 12), dp(activity, 12), dp(activity, 12), dp(activity, 12));
                        listIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                        groupHeader.addView(listIcon, new LinearLayout.LayoutParams(controlSize, controlSize));
                        underlineRecordingRow(groupHeader, groupTitle, dark);
                        group.addView(groupHeader, new LinearLayout.LayoutParams(-1, -2));
                        groupHeaders.put(groupId, groupHeader);
                        groupTitles.put(groupId, groupTitle);
                        LinearLayout entries = new LinearLayout(activity);
                        entries.setOrientation(LinearLayout.VERTICAL);
                        group.addView(entries, new LinearLayout.LayoutParams(-1, -2));
                        groupedCards.put(groupId, entries);
                    }
                    groupedCards.get(groupId).addView(card, cardParams);
                } else {
                    list.addView(card, cardParams);
                }
                cards.add(card);

                LinearLayout details = new LinearLayout(activity);
                details.setOrientation(LinearLayout.VERTICAL);
                String date = android.text.format.DateFormat.format("dd/MM/yyyy · HH:mm", row.added * 1000).toString();
                TextView dateView = ZaloUi.text(activity, "", dark);
                dateView.setText(date);
                dateView.setTextColor(text);
                dateView.setTextSize(14);
                boolean incoming = "IN".equals(row.direction);
                boolean knownDirection = !row.direction.isEmpty();
                int directionColor = incoming ? (dark ? 0xFFFF8791 : 0xFFB91F39)
                    : knownDirection ? (dark ? 0xFF91C9FF : 0xFF155BC4) : muted;
                LinearLayout dateLine = new LinearLayout(activity);
                dateLine.setGravity(android.view.Gravity.CENTER_VERTICAL);
                if (fullScreen) {
                    TextView number = ZaloUi.text(activity, "", dark);
                    number.setTextColor(muted);
                    number.setTextSize(13);
                    number.setVisibility(View.GONE);
                    LinearLayout.LayoutParams numberPlacement = new LinearLayout.LayoutParams(dp(activity, 28), -2);
                    dateLine.addView(number, numberPlacement);
                    rowNumbers.add(number);

                    TextView time = ZaloUi.text(activity, "", dark);
                    time.setText(android.text.format.DateFormat.format("HH:mm", row.added * 1000));
                    time.setTextSize(14);
                    time.setTextColor(text);
                    time.setVisibility(View.GONE);
                    LinearLayout.LayoutParams timePlacement = new LinearLayout.LayoutParams(-2, -2);
                    timePlacement.setMarginStart(dp(activity, 12));
                    dateLine.addView(dateView);
                    dateLine.addView(time, timePlacement);
                    rowTimes.add(time);
                } else {
                    dateLine.addView(dateView);
                }
                if (knownDirection) {
                    TextView badge = new TextView(activity);
                    badge.setText(row.direction);
                    badge.setContentDescription(incoming ? "Cuộc gọi đến" : "Cuộc gọi đi");
                    badge.setTextColor(directionColor);
                    badge.setTextSize(11);
                    badge.setTypeface(null, android.graphics.Typeface.BOLD);
                    badge.setGravity(android.view.Gravity.CENTER);
                    android.graphics.drawable.GradientDrawable badgeBackground =
                        new android.graphics.drawable.GradientDrawable();
                    badgeBackground.setCornerRadius(dp(activity, 5));
                    badgeBackground.setColor(incoming ? (dark ? 0xFF49272F : 0xFFFCE3E8)
                        : (dark ? 0xFF223C5A : 0xFFE0EDFF));
                    badge.setBackground(badgeBackground);
                    int badgeWidth = (int) Math.ceil(badge.getPaint().measureText("OUT")) + dp(activity, 10);
                    int badgeHeight = badge.getPaint().getFontMetricsInt(null) + dp(activity, 4);
                    LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(badgeWidth, badgeHeight);
                    badgeParams.setMarginStart(dp(activity, fullScreen ? 14 : 6));
                    dateLine.addView(badge, badgeParams);
                    if (row.isVideo()) {
                        View camera = new VideoBadge(activity, directionColor);
                        camera.setBackground(badgeBackground.getConstantState().newDrawable().mutate());
                        camera.setContentDescription("Bản ghi video");
                        LinearLayout.LayoutParams videoParams = new LinearLayout.LayoutParams(badgeWidth, badgeHeight);
                        videoParams.setMarginStart(dp(activity, 5));
                        dateLine.addView(camera, videoParams);
                    }
                }
                details.addView(dateLine);
                TextView duration = ZaloUi.text(activity, "", dark);
                duration.setText(ConversationFolders.withFolderLabel(activity,
                    fullScreen ? 0 : labelColors.getOrDefault(row.conversationKey, 0), durationText(row.duration)));
                duration.setTextColor(directionColor);

                duration.setTextSize(13);
                LinearLayout subline = new LinearLayout(activity);
                subline.setGravity(android.view.Gravity.CENTER_VERTICAL);
                subline.addView(duration);
                Wave wave = new Wave(activity, directionColor);
                wave.setVisibility(View.INVISIBLE);
                android.widget.FrameLayout scrubber = new android.widget.FrameLayout(activity);
                scrubber.addView(wave, new android.widget.FrameLayout.LayoutParams(-1, dp(activity, 16),
                    android.view.Gravity.CENTER_VERTICAL));
                android.widget.SeekBar seek = new android.widget.SeekBar(activity);
                seek.setVisibility(View.INVISIBLE);
                seek.setContentDescription("Tua bản ghi " + date);
                seek.setProgressDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                seek.setSplitTrack(false);
                int thumbSize = dp(activity, 12);
                android.graphics.drawable.GradientDrawable thumb = new android.graphics.drawable.GradientDrawable();
                thumb.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                thumb.setSize(thumbSize, thumbSize);
                thumb.setColor(directionColor);
                seek.setThumb(thumb);
                seek.setThumbOffset(thumbSize / 2);
                seek.setPaddingRelative(thumbSize / 2, 0, thumbSize / 2, 0);
                scrubber.addView(seek, new android.widget.FrameLayout.LayoutParams(-1, -1));
                LinearLayout.LayoutParams waveParams = new LinearLayout.LayoutParams(0, dp(activity, 24), 1);
                waveParams.setMarginStart(dp(activity, 9));
                subline.addView(scrubber, waveParams);
                details.addView(subline);
                card.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
                underlineRecordingRow(card, details, dark);

                Button playButton = new PlaybackButton(activity, text);
                playButton.setBackground(roundButton(activity, android.graphics.Color.TRANSPARENT,
                    dark ? 0x807DB4F1 : 0x807494B8));
                playButtons.add(playButton);
                playButton.setContentDescription("Nghe bản ghi " + date);

                card.addView(playButton, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
                CheckBox choice = new CheckBox(activity);
                styleSelectionBox(choice, muted, false);
                choice.setContentDescription("Chọn bản ghi " + (index + 1));
                choices.add(choice);
                choice.setVisibility(View.GONE);
                choice.setOnCheckedChangeListener((button, checked) -> {
                    if (checked) selected.add(row);
                    else selected.remove(row);
                    styleSelectionBox(button, muted, checked);
                    trash.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);
                    if (actions.getVisibility() == View.VISIBLE) share.setEnabled(!selected.isEmpty());

                    boolean allChecked = !selected.isEmpty();
                    for (int i = 0; i < choices.size(); i++) {
                        if (cards.get(i).isShown() && !choices.get(i).isChecked()) allChecked = false;
                    }
                    selectAll.setContentDescription(allChecked ? "Bỏ chọn tất cả" : "Chọn tất cả");
                    selectAll.setChecked(allChecked);
                    styleSelectionBox(selectAll, muted, selectAll.isChecked());
                });
                card.addView(choice, 0, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
                View.OnLongClickListener enterSelection = view -> {
                    playback.close();
                    actions.setVisibility(View.VISIBLE);
                    summary.setVisibility(View.VISIBLE);
                    selectAll.setVisibility(View.VISIBLE);
                    filter.setVisibility(View.GONE);
                    search.setVisibility(View.GONE);
                    if (keyboard != null) keyboard.hideSoftInputFromWindow(nameSearch.getWindowToken(), 0);
                    nameSearch.clearFocus();
                    nameSearch.setEnabled(false);
                    share.setContentDescription("Chia sẻ bản ghi đã chọn");
                    for (int i = 0; i < choices.size(); i++) {
                        if (cards.get(i).isShown()) choices.get(i).setVisibility(View.VISIBLE);
                    }
                    for (Button item : playButtons) item.setVisibility(View.GONE);
                    choice.setChecked(true);
                    return true;
                };
                card.setOnLongClickListener(enterSelection);
                details.setOnLongClickListener(enterSelection);
                playButton.setOnLongClickListener(enterSelection);
                View.OnClickListener onRowClick = view -> {
                    if (actions.getVisibility() == View.VISIBLE) choice.toggle();
                    else if (row.isVideo()) {
                        playback.close();
                        showVideo(activity, row);
                    } else playback.toggle(row, wave, seek, playButton, date);
                };
                card.setOnClickListener(onRowClick);
                details.setOnClickListener(onRowClick);
                playButton.setOnClickListener(onRowClick);
            }
            selectAll.setOnClickListener(view -> {
                boolean check = selectAll.isChecked();
                for (int i = 0; i < choices.size(); i++) {
                    if (cards.get(i).isShown()) choices.get(i).setChecked(check);
                }
            });
            Runnable exitSelection = () -> {
                for (CheckBox choice : choices) {
                    choice.setChecked(false);
                    choice.setVisibility(View.GONE);
                }
                actions.setVisibility(View.GONE);
                summary.setVisibility(split[0] ? View.GONE : View.VISIBLE);
                selectAll.setVisibility(View.GONE);
                filter.setVisibility(View.VISIBLE);
                if (fullScreen && !split[0]) search.setVisibility(View.VISIBLE);
                nameSearch.setEnabled(true);
                share.setEnabled(!visibleRows.isEmpty());
                share.setContentDescription("Chia sẻ bản ghi đang hiển thị");
                for (Button item : playButtons) item.setVisibility(View.VISIBLE);
            };

            Runnable applyFilter = () -> {
                String query = searchKey(nameSearch.getText().toString());
                visibleRows.clear();
                java.util.Map<String, Integer> matches = new java.util.HashMap<>();
                for (int i = 0; i < rows.size(); i++) {
                    Recording row = rows.get(i);
                    boolean visible = currentFilter[0].includes(row)
                        && (split[0] ? peerKey(row).equals(currentPeer[0]) : query.isEmpty() || searchKey(row.caller).contains(query));
                    cards.get(i).setVisibility(visible ? View.VISIBLE : View.GONE);
                    if (visible) {
                        visibleRows.add(row);
                        if (fullScreen) {
                            int number = matches.merge(peerKey(row), 1, Integer::sum);
                            rowNumbers.get(i).setText(number + ".");
                        }
                    }
                }
                groupContainers.forEach((id, group) -> {
                    int found = matches.getOrDefault(id, 0);
                    group.setVisibility(found > 0 ? View.VISIBLE : View.GONE);
                    TextView groupTitle = groupTitles.get(id);
                    LinearLayout groupHeader = groupHeaders.get(id);
                    groupHeader.setVisibility(split[0] ? View.GONE : View.VISIBLE);
                    android.widget.FrameLayout avatar = (android.widget.FrameLayout) groupHeader.getChildAt(0);
                    if (!split[0] && found > 0 && avatar.getChildCount() == 0) {
                        bindCallerAvatar(avatar, conversations.get(id), avatarSize, text, cardColor);
                    }
                    boolean expanded = id.equals(expandedGroup[0]);
                    groupedCards.get(id).setVisibility(split[0] || expanded ? View.VISIBLE : View.GONE);
                    Recording first = conversations.get(id);
                    android.text.SpannableStringBuilder label = new android.text.SpannableStringBuilder(
                        callerLabel(first));
                    groupCounts.get(id).setText(Integer.toString(found));
                    CharSequence caption = captions.getOrDefault(first.conversationKey, "");
                    if (caption.length() > 0) {
                        label.append("\n");
                        int start = label.length();
                        label.append(caption);
                        label.setSpan(new android.text.style.ForegroundColorSpan(muted), start, label.length(), 0);
                        label.setSpan(new android.text.style.RelativeSizeSpan(0.85f), start, label.length(), 0);
                    }
                    groupTitle.setText(label);
                    groupHeader.setSelected(expanded);
                    groupHeader.getChildAt(groupHeader.getChildCount() - 1).setRotation(expanded ? 180f : 0f);
                    groupHeader.setContentDescription(label + ", " + found + " bản ghi" + (expanded ? ", đang mở" : ", đang thu gọn"));
                });
                count.setText(split[0] ? "" : summaryText(visibleRows));
                filter.setColorFilter(split[0] ? (currentFilter[0] == DirectionFilter.ALL ? 0xFFFFFFFF : 0xFFD6EBFF)
                    : currentFilter[0] == DirectionFilter.ALL ? muted : dark ? 0xFF91C9FF : 0xFF155BC4);
                filter.setContentDescription("Lọc cuộc gọi · " + currentFilter[0].label);
                share.setEnabled(!visibleRows.isEmpty());
                share.setContentDescription(currentFilter[0] == DirectionFilter.ALL && query.isEmpty()
                    ? "Chia sẻ toàn bộ bản ghi" : "Chia sẻ bản ghi đang hiển thị");
            };
            groupHeaders.forEach((id, groupHeader) -> groupHeader.setOnClickListener(view -> {
                playback.close();
                exitSelection.run();
                expandedGroup[0] = id.equals(expandedGroup[0]) ? null : id;
                applyFilter.run();
            }));
            android.widget.ScrollView peerScroll = fullScreen ? new android.widget.ScrollView(activity) : null;
            if (fullScreen) {
                libraryHeader.follow(peerScroll);
                peerHeader.follow(scroll);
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
                for (Recording row : rows) recordingCounts.merge(peerKey(row), 1, Integer::sum);
                Runnable renderPeers = () -> {
                    peerList.removeAllViews();
                    String query = searchKey(peerSearch.getText().toString());
                    conversations.forEach((id, row) -> {
                        String caller = callerLabel(row);
                        if (!searchKey(caller).contains(query)) return;
                        LinearLayout choice = new LinearLayout(activity);
                        choice.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        choice.setFocusable(true);
                        choice.setPaddingRelative(dp(activity, 12), 0, dp(activity, 8), 0);
                        android.widget.FrameLayout avatar = new android.widget.FrameLayout(activity);
                        LinearLayout.LayoutParams avatarPlacement = new LinearLayout.LayoutParams(dp(activity, avatarSize), dp(activity, avatarSize));
                        avatarPlacement.setMarginEnd(dp(activity, 12));
                        choice.addView(avatar, avatarPlacement);
                        bindCallerAvatar(avatar, row, avatarSize, text, cardColor);
                        TextView label = ZaloUi.text(activity, "", dark);
                        label.setTextColor(text);
                        label.setMaxLines(3);
                        android.text.SpannableStringBuilder caption = new android.text.SpannableStringBuilder(caller).append("\n");
                        int captionStart = caption.length();
                        caption.append(ConversationFolders.withFolderLabel(activity,
                            labelColors.getOrDefault(row.conversationKey, 0), recordingCounts.get(id) + " bản ghi"));
                        caption.setSpan(new android.text.style.ForegroundColorSpan(muted), captionStart, caption.length(), 0);
                        caption.setSpan(new android.text.style.RelativeSizeSpan(0.85f), captionStart, caption.length(), 0);
                        label.setText(caption);
                        choice.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
                        boolean active = id.equals(currentPeer[0]);
                        choice.setSelected(active);
                        if (active) label.setTextColor(dark ? 0xFF91C9FF : 0xFF155BC4);
                        choice.setBackgroundResource(selectableBackground(activity));

                        underlineRecordingRow(choice, label, dark);
                        choice.setPaddingRelative(dp(activity, 12), 0, dp(activity, 8), 0);
                        choice.setOnClickListener(view -> {
                            if (id.equals(currentPeer[0])) return;
                            playback.close();
                            exitSelection.run();
                            boolean changed = !id.equals(currentPeer[0]);
                            currentPeer[0] = id;
                            swipeDetail.setDetailVisible(true);
                            if (changed) FoldReturnSwipe.slideIn(detail);
                            peerTitle.setText(caller);
                            bindCallerAvatar(peerAvatar, row, 44, text, cardColor);
                            selectRecordingPeer(peerList, choice, text, dark);
                            applyFilter.run();
                            scroll.scrollTo(0, 0);
                        });
                        choice.setMinimumHeight(dp(activity, 68));
                        peerList.addView(choice, new LinearLayout.LayoutParams(-1, -2));
                    });
                };
                clearDetail[0] = () -> {
                    playback.close();
                    if (actions.getVisibility() == View.VISIBLE) exitSelection.run();
                    currentPeer[0] = null;
                    visibleRows.clear();
                    share.setEnabled(false);
                    selectRecordingPeer(peerList, null, text, dark);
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
                    search.setVisibility(wide ? View.GONE : View.VISIBLE);
                    peers.setVisibility(wide ? View.VISIBLE : View.GONE);
                    divider.setVisibility(wide ? View.VISIBLE : View.GONE);
                    peerHeaderRow.setVisibility(wide ? View.VISIBLE : View.GONE);
                    libraryHeader.setFrosted(wide);
                    peerHeader.setFrosted(wide);
                    LinearLayout headerColumn = wide ? peers : panel;
                    if (headerRow.getParent() != headerColumn) {
                        ((ViewGroup) headerRow.getParent()).removeView(headerRow);
                        headerColumn.addView(headerRow, 0, new LinearLayout.LayoutParams(-1, headerHeight));
                    }
                    if (dock != null) {
                        if (dock.getParent() instanceof ViewGroup) ((ViewGroup) dock.getParent()).removeView(dock);
                        (wide ? peers : panel).addView(dock, new LinearLayout.LayoutParams(-1, dock.getMinimumHeight()));
                    }
                    ((ViewGroup) filter.getParent()).removeView(filter);
                    if (wide) peerHeading.addView(filter, new LinearLayout.LayoutParams(controlSize, controlSize));
                    else summary.addView(filter, 0, filterPlacement);
                    ((ViewGroup) share.getParent()).removeView(share);
                    (wide ? peerHeading : header).addView(share, new LinearLayout.LayoutParams(controlSize, controlSize));
                    if (wide && currentPeer[0] == null && !conversations.isEmpty()) {
                        currentPeer[0] = conversations.keySet().iterator().next();
                    }
                    swipeDetail.setDetailVisible(!wide || currentPeer[0] != null);
                    Recording current = conversations.get(currentPeer[0]);
                    peerTitle.setText(current == null ? "Không có bản ghi" : callerLabel(current));
                    bindCallerAvatar(peerAvatar, current, 44, text, cardColor);
                    summary.setVisibility(wide ? View.GONE : View.VISIBLE);
                    if (wide) {
                        nameSearch.setVisibility(View.GONE);
                        count.setVisibility(View.VISIBLE);
                        renderPeers.run();
                    } else if (!nameSearch.getText().toString().isEmpty()) {
                        count.setVisibility(View.GONE);
                        nameSearch.setVisibility(View.VISIBLE);
                    }
                    for (int i = 0; i < rows.size(); i++) {
                        LinearLayout card = (LinearLayout) cards.get(i);
                        card.setPaddingRelative(dp(activity, wide ? 64 : 16 + avatarSize), 0, dp(activity, 4), 0);
                        TextView number = rowNumbers.get(i);
                        TextView time = rowTimes.get(i);
                        LinearLayout dateLine = (LinearLayout) number.getParent();
                        TextView date = (TextView) dateLine.getChildAt(1);
                        date.setText(android.text.format.DateFormat.format(
                            "dd/MM/yyyy", rows.get(i).added * 1000));
                        number.setVisibility(View.VISIBLE);
                        time.setVisibility(View.VISIBLE);
                        if (dateLine.getChildCount() > 3) {
                            View badge = dateLine.getChildAt(3);
                            LinearLayout.LayoutParams placement = (LinearLayout.LayoutParams) badge.getLayoutParams();
                            placement.setMarginStart(dp(activity, 14));
                            badge.setLayoutParams(placement);
                        }
                    }
                    applyFilter.run();
                };
                int widthDp = activity.getResources().getConfiguration().screenWidthDp;
                updateLayout.accept(ZenPrefs.bool(activity, ZenPrefs.FOLD_MESSAGES, false) && widthDp >= 600);
                body.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    int width = FoldMessages.listColumnWidth(body, right - left);
                    if (split[0] && peerColumn.width != width) {
                        peerColumn.width = width;
                        peers.setLayoutParams(peerColumn);
                    }
                });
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
                    scroll.scrollTo(0, 0);
                }));
            nameSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence value, int start, int before, int count) {
                    playback.close();
                    applyFilter.run();
                    scroll.scrollTo(0, 0);
                }
                @Override public void afterTextChanged(android.text.Editable value) {}
            });
            search.setOnClickListener(view -> {
                boolean opening = nameSearch.getVisibility() != View.VISIBLE;
                nameSearch.setVisibility(opening ? View.VISIBLE : View.GONE);
                count.setVisibility(opening ? View.GONE : View.VISIBLE);
                search.setImageDrawable(recordingIcon(activity, opening ? "zds_ic_close_line_24" : "zds_ic_search_line_24",
                    opening ? android.R.drawable.ic_menu_close_clear_cancel : android.R.drawable.ic_menu_search));
                search.setContentDescription(opening ? "Đóng tìm kiếm" : "Tìm theo tên người gọi");
                if (opening) {
                    nameSearch.requestFocus();
                    if (keyboard != null) nameSearch.post(() -> keyboard.showSoftInput(nameSearch,
                        android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT));
                } else {
                    if (keyboard != null) keyboard.hideSoftInputFromWindow(nameSearch.getWindowToken(), 0);
                    nameSearch.clearFocus();
                    nameSearch.setText("");
                }
            });

            Runnable goBack = () -> {
                if (actions.getVisibility() == View.VISIBLE) exitSelection.run();
                else if (split[0] && currentPeer[0] != null) {
                    detail.clearAnimation();
                    if (app.template.extension.zalo.messages.ThanosEffect.isEnabled(activity)) {
                        app.template.extension.zalo.messages.ThanosEffect.animateBackSurface(detail);
                        swipeDetail.setDetailVisible(false);
                        clearDetail[0].run();
                    } else {
                        swipeDetail.closeDetail();
                    }
                }
                else {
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
                        || (actions.getVisibility() != View.VISIBLE && !split[0])) return false;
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
                window.setLayout(dp(activity, Math.min(380, Math.max(1, config.screenWidthDp - 24))),
                    dp(activity, Math.min(340, Math.max(1, config.screenHeightDp - 32))));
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
        private final LiquidGlassView glass;
        private final int color;

        RecordingHeader(View controls, int color) {
            super(controls.getContext());
            this.controls = controls;
            this.color = color;
            glass = new LiquidGlassView(getContext());
            glass.setCornerRadius(0f);
            glass.setBlurOnly(true);
            glass.setPressEffect(false);
            glass.setBlurRadius(dp(getContext(), 3));
            glass.setSampleNearestSourceEdge(true);
            glass.setBackdropBaseColor(color);
            glass.setTints((color & 0x00FFFFFF) | 0xE6000000, color, 0);
            glass.setVisibility(GONE);
            glass.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(glass, new LayoutParams(-1, -1));
            addView(controls, new LayoutParams(-1, -1));
        }

        @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
            int checkpoint = canvas.save();
            canvas.clipRect(0, 0, getWidth(), getHeight());
            super.dispatchDraw(canvas);
            canvas.restoreToCount(checkpoint);
        }

        void follow(View source) {
            glass.setBackdropSource(source);
            source.setOnScrollChangeListener((view, x, y, oldX, oldY) -> glass.invalidate());
        }

        void setFrosted(boolean enabled) {
            controls.setBackgroundColor(enabled ? android.graphics.Color.TRANSPARENT : color);
            glass.setVisibility(enabled ? VISIBLE : GONE);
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

    private static final class InlinePlayback {
        private final Activity activity;
        private MediaPlayer player;
        private android.media.audiofx.Visualizer visualizer;
        private Wave wave;
        private android.widget.SeekBar seek;
        private Button button;
        private String date;
        private boolean prepared;
        private boolean dragging;
        private boolean waitingForSeek;
        private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        private final Runnable tick = new Runnable() {
            @Override public void run() {
                if (!prepared || player == null) return;
                try {
                    if (!dragging && !waitingForSeek) seek.setProgress(player.getCurrentPosition());
                    if (player.isPlaying()) handler.postDelayed(this, 50);
                } catch (RuntimeException failure) { failed(); }
            }
        };

        InlinePlayback(Activity activity) { this.activity = activity; }

        void toggle(Recording recording, Wave target, android.widget.SeekBar slider, Button control, String label) {
            if (wave == target) {
                if (!prepared) return;
                try {
                    if (player.isPlaying()) player.pause();
                    else player.start();
                    updateButton(player.isPlaying());
                    refreshProgress();
                } catch (RuntimeException failure) { failed(); }
                return;
            }
            close();
            wave = target;
            seek = slider;
            button = control;
            date = label;
            try {
                player = new MediaPlayer();
                if ("file".equals(recording.uri.getScheme())) player.setDataSource(recording.uri.getPath());
                else player.setDataSource(activity, recording.uri);
                player.setOnPreparedListener(ready -> {
                    if (ready != player) return;
                    prepared = true;
                    try {
                        attachWave(ready.getAudioSessionId());
                        ready.start();
                        wave.setVisibility(View.VISIBLE);
                        bindSeek(ready.getDuration());
                        updateButton(true);
                        refreshProgress();
                    } catch (RuntimeException failure) { failed(); }
                });
                player.setOnCompletionListener(done -> { if (done == player) close(); });
                player.setOnSeekCompleteListener(done -> {
                    if (done == player) {
                        waitingForSeek = false;
                        refreshProgress();
                    }
                });
                player.setOnErrorListener((failedPlayer, what, extra) -> {
                    if (failedPlayer == player) failed();
                    return true;
                });
                player.prepareAsync();
            } catch (IOException | RuntimeException failure) { failed(); }
        }

        private void bindSeek(int duration) {
            if (duration <= 0) return;
            seek.setMax(duration);
            seek.setProgress(0);
            seek.setKeyProgressIncrement(Math.min(duration, 5000));
            seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override public void onStartTrackingTouch(android.widget.SeekBar bar) { dragging = true; }
                @Override public void onStopTrackingTouch(android.widget.SeekBar bar) {
                    dragging = false;
                    seekTo(bar.getProgress());
                }
                @Override public void onProgressChanged(android.widget.SeekBar bar, int value, boolean fromUser) {
                    if (fromUser && !dragging) seekTo(value);
                }
            });
            seek.setVisibility(View.VISIBLE);
        }

        private void seekTo(int milliseconds) {
            if (!prepared) return;
            try {
                waitingForSeek = true;
                player.seekTo(milliseconds, MediaPlayer.SEEK_CLOSEST);
            } catch (RuntimeException failure) { failed(); }
        }

        private void refreshProgress() {
            handler.removeCallbacks(tick);
            handler.post(tick);
        }

        private void attachWave(int session) {
            if (session <= 0) return;
            try {
                visualizer = new android.media.audiofx.Visualizer(session);
                visualizer.setDataCaptureListener(new android.media.audiofx.Visualizer.OnDataCaptureListener() {
                    @Override public void onWaveFormDataCapture(android.media.audiofx.Visualizer effect, byte[] samples, int rate) {
                        if (effect == visualizer && wave != null && player.isPlaying()) wave.update(samples);
                    }
                    @Override public void onFftDataCapture(android.media.audiofx.Visualizer effect, byte[] fft, int rate) {}
                }, Math.min(20000, android.media.audiofx.Visualizer.getMaxCaptureRate()), true, false);
                visualizer.setEnabled(true);
            } catch (RuntimeException unavailable) {
                if (visualizer != null) visualizer.release();
                visualizer = null;
            }
        }

        private void updateButton(boolean playing) {
            button.setActivated(playing);
            button.invalidate();
            button.setContentDescription((playing ? "Tạm dừng bản ghi " : "Nghe bản ghi ") + date);
        }

        private void failed() {
            close();
            Toast.makeText(activity, "Không phát được bản ghi", Toast.LENGTH_SHORT).show();
        }

        void close() {
            handler.removeCallbacks(tick);
            dragging = false;
            waitingForSeek = false;
            if (visualizer != null) {
                visualizer.release();
                visualizer = null;
            }
            if (player != null) {
                player.release();
                player = null;
            }
            prepared = false;
            if (wave != null) {
                wave.setVisibility(View.INVISIBLE);
                wave.clear();
                seek.setVisibility(View.INVISIBLE);
                seek.setOnSeekBarChangeListener(null);
                seek = null;
                updateButton(false);
                wave = null;
                button = null;
            }
        }
    }

    private static final class Wave extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final float[] peaks = new float[16];

        Wave(Context context, int color) {
            super(context);
            paint.setColor(color);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(dp(context, 2));
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void update(byte[] samples) {
            for (int index = 0; index < peaks.length; index++) {
                int peak = 0;
                for (int i = index * samples.length / peaks.length; i < (index + 1) * samples.length / peaks.length; i++) {
                    peak = Math.max(peak, Math.abs((samples[i] & 255) - 128));
                }
                peaks[index] += (peak / 128f - peaks[index]) * 0.35f;
            }
            invalidate();
        }

        void clear() {
            java.util.Arrays.fill(peaks, 0f);
            invalidate();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            float center = getHeight() / 2f;
            float width = getWidth() / (float) peaks.length;
            path.rewind();
            path.moveTo(0, center);
            for (int index = 0; index < peaks.length; index++) {
                float x = index * width;
                float crest = center + (index % 2 == 0 ? -1 : 1) * center * peaks[index];
                path.cubicTo(x + width * .28f, crest, x + width * .72f, crest, x + width, center);
            }
            canvas.drawPath(path, paint);
        }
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
