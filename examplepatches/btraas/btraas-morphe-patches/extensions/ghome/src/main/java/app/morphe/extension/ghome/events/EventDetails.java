package app.morphe.extension.ghome.events;

import static app.morphe.extension.shared.StringRef.str;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.ghome.settings.CameraSettings;
import app.morphe.extension.shared.Logger;

/**
 * The event details sheet gets a Morphe section: whether the event and its clip are saved on the
 * device, how long they are kept, and a button that copies the saved clip to the gallery.
 */
@SuppressWarnings("unused")
public final class EventDetails {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** How the sheet gets its event: "fragmentMethod,field,valueMethod". Modified during patching. */
    private static String sessionPath() {
        return "";
    }

    /** The details sheet being created. */
    private static java.lang.ref.WeakReference<Object> sheet;

    /** Injection point. Called with the details sheet as it creates its view. */
    public static void onSheet(Object fragment) {
        sheet = new java.lang.ref.WeakReference<>(fragment);
    }

    /**
     * Injection point. Called with the details sheet's content view (onCreateView's result).
     * Returns the view to use: the content with the Morphe section.
     */
    public static View wrap(View content) {
        try {
            Object fragment = sheet == null ? null : sheet.get();
            if (fragment == null) return content;
            Context context = content.getContext();
            // The app's content, then the Morphe section; the save icon floats next to the
            // app's download button.
            android.widget.FrameLayout wrapper = new android.widget.FrameLayout(context);
            wrapper.addView(content, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout section = section(context);
            section.setVisibility(View.GONE);
            wrapper.addView(section, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            SaveIcon save = new SaveIcon(context);
            save.setVisibility(View.GONE);
            save.setContentDescription(str("morphe_ghome_save_to_gallery"));
            wrapper.addView(save, new android.widget.FrameLayout.LayoutParams(dp(context, 48), dp(context, 48)));
            // Covers the app's download button once Google no longer has the clip: dims it, and
            // explains instead of a failing download.
            View blocker = new View(context);
            blocker.setVisibility(View.GONE);
            blocker.setClickable(true);
            blocker.setOnClickListener(v -> Toast.makeText(v.getContext(),
                    str("morphe_ghome_clip_unavailable"),
                    Toast.LENGTH_LONG).show());
            wrapper.addView(blocker, new android.widget.FrameLayout.LayoutParams(dp(context, 48), dp(context, 48)));
            poll(fragment, section, save, content, blocker);
            return wrapper;
        } catch (Exception ex) {
            Logger.printException(() -> "EventDetails failure", ex);
            return content;
        }
    }

    /** Updates the section every second while the sheet is shown. */
    private static void poll(Object fragment, LinearLayout section, SaveIcon save, View content, View blocker) {
        java.lang.ref.WeakReference<Object> sheetRef = new java.lang.ref.WeakReference<>(fragment);
        MAIN.postDelayed(new Runnable() {
            boolean seen;
            int waits;

            @Override
            public void run() {
                Object fragment = sheetRef.get();
                if (section.isAttachedToWindow()) seen = true;
                // Gone, or never shown.
                else if (seen || ++waits > 10 || fragment == null) return;
                try {
                    Object session = session(fragment);
                    File clip = render(section, session);
                    placeSaveIcon(save, content, clip, section);
                    placeBlocker(blocker, save, content, session);
                } catch (Exception ex) {
                    Logger.printInfo(() -> "EventDetails render failure", ex);
                }
                MAIN.postDelayed(this, 1000);
            }
        }, 200);
    }

    private static Object session(Object fragment) throws Exception {
        String[] path = sessionPath().split(",");
        if (path.length != 3) return null;
        Method getter = find(fragment.getClass(), path[0]);
        if (getter == null) return null;
        Object model = getter.invoke(fragment);
        if (model == null) return null;
        Field field = null;
        for (Class<?> type = model.getClass(); type != null && field == null; type = type.getSuperclass()) {
            try {
                field = type.getDeclaredField(path[1]);
            } catch (NoSuchFieldException ignored) {
            }
        }
        if (field == null) return null;
        field.setAccessible(true);
        Object flow = field.get(model);
        if (flow == null) return null;
        Method value = find(flow.getClass(), path[2]);
        return value == null ? null : value.invoke(flow);
    }

    private static Method find(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterTypes().length == 0
                        && method.getReturnType() != void.class) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        return null;
    }

    private static LinearLayout section(Context context) {
        LinearLayout section = new LinearLayout(context);
        section.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 16);
        section.setPadding(pad, dp(context, 4), pad, dp(context, 16));

        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text(context, str("morphe_ghome_saved_on_device"), 16, true);
        header.addView(title);
        TextView tag = text(context, "Morphe", 11, true);
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(context, 10));
        pill.setColor(themeColor(context, android.R.attr.colorAccent) & 0x33FFFFFF);
        tag.setBackground(pill);
        tag.setPadding(dp(context, 8), dp(context, 2), dp(context, 8), dp(context, 2));
        LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagParams.setMarginStart(dp(context, 8));
        header.addView(tag, tagParams);
        section.addView(header);

        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout lines = new LinearLayout(context);
        lines.setOrientation(LinearLayout.VERTICAL);
        lines.addView(text(context, "", 14, false));
        lines.addView(text(context, "", 14, false));
        row.addView(lines, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(context, 4);
        section.addView(row, rowParams);
        return section;
    }

    private static File render(LinearLayout section, Object session) {
        String sessionId = session == null ? null : EventSaver.sessionId(session);
        SavedEvent event = sessionId == null ? null : EventStore.cached(sessionId);
        SaveStatus status = sessionId == null ? null : SaveStatus.peek(sessionId);
        if (event == null && status == null) {
            section.setVisibility(View.GONE);
            return null;
        }
        section.setVisibility(View.VISIBLE);
        LinearLayout row = (LinearLayout) section.getChildAt(1);
        LinearLayout lines = (LinearLayout) row.getChildAt(0);
        TextView eventLine = (TextView) lines.getChildAt(0);
        TextView clipLine = (TextView) lines.getChildAt(1);

        long now = System.currentTimeMillis();
        String deviceId = event != null ? event.deviceId : null;
        if (event != null) {
            long left = event.startMillis + TimeUnit.HOURS.toMillis(Math.max(1, CameraSettings.eventHistoryHours(deviceId))) - now;
            eventLine.setText(str("morphe_ghome_event_saved", left(left)));
        } else {
            eventLine.setText(str(status.event == SaveStatus.State.FAILED ? "morphe_ghome_event_failed" : "morphe_ghome_event_saving"));
        }

        File clip = event == null ? null : new File(event.folder, "video.mp4");
        boolean clipSaved = event != null && event.videoUri != null && clip.exists();
        SaveStatus.State video = status == null ? SaveStatus.State.NONE : status.video;
        if (clipSaved) {
            long left = event.startMillis + TimeUnit.HOURS.toMillis(Math.max(1, CameraSettings.eventVideoHours(deviceId))) - now;
            clipLine.setText(str("morphe_ghome_clip_saved", android.text.format.DateFormat
                    .getTimeFormat(clipLine.getContext()).format(new java.util.Date(clip.lastModified())), left(left)));
        } else if (video == SaveStatus.State.ACTIVE) {
            clipLine.setText(status.videoProgress >= 0 ? str("morphe_ghome_clip_saving_progress", status.videoProgress) : str("morphe_ghome_clip_saving"));
        } else if (video == SaveStatus.State.WAITING) {
            clipLine.setText(str("morphe_ghome_clip_waiting"));
        } else if (video == SaveStatus.State.FAILED) {
            clipLine.setText(str("morphe_ghome_clip_failed"));
        } else if (video == SaveStatus.State.EXPIRED) {
            clipLine.setText(str("morphe_ghome_clip_too_old"));
        } else {
            clipLine.setText(str("morphe_ghome_clip_not_saved"));
        }

        if (!clipSaved) return null;
        section.setTag(new Object[]{(event.title == null || event.title.isEmpty() ? str("morphe_ghome_camera_event") : event.title)
                + " " + event.sessionId, event.startMillis});
        return clip;
    }

    /** Puts the save icon left of the app's download button (found by its accessibility label). */
    private static void placeSaveIcon(SaveIcon save, View content, File clip, LinearLayout section) {
        if (section.getVisibility() == View.GONE) {
            save.setVisibility(View.GONE);
            return;
        }
        android.graphics.Rect download = findButton(content, appString(content.getContext(), DOWNLOAD_LABEL));
        // Without a cloud clip (saved events) the sheet has no download button: next to thumb down.
        android.graphics.Rect thumbDown = download != null ? null : findButton(content, appString(content.getContext(), THUMB_DOWN_LABEL));
        android.graphics.Rect anchor = download != null ? download : thumbDown;
        if (anchor == null) {
            save.setVisibility(View.GONE);
            if (section.getVisibility() == View.VISIBLE) section.setVisibility(View.INVISIBLE);
            return;
        }
        if (section.getVisibility() == View.INVISIBLE) section.setVisibility(View.VISIBLE);
        int[] origin = new int[2];
        ((View) save.getParent()).getLocationOnScreen(origin);
        // The label's bounds are the icon; the button's circle is larger.
        int size = Math.round(anchor.height() * 1.68f);
        // The section goes under the app's button row.
        section.setY(anchor.centerY() + size / 2f - origin[1] + dp(save.getContext(), 16));
        ViewGroup.LayoutParams params = save.getLayoutParams();
        if (params.width != size) {
            params.width = size;
            params.height = size;
            save.setLayoutParams(params);
        }
        save.setX(download != null
                ? download.centerX() - origin[0] - size * 1.5f - dp(save.getContext(), 12)
                : anchor.centerX() - origin[0] + size / 2f + dp(save.getContext(), 12));
        save.setY(anchor.centerY() - origin[1] - size / 2f);
        if (clip == null) {
            save.setVisibility(View.GONE);
            return;
        }
        save.setVisibility(View.VISIBLE);
        Object[] info = (Object[]) section.getTag();
        save.setOnClickListener(v -> saveToGallery(v.getContext(), clip, (String) info[0], (Long) info[1]));
    }

    /** Greys out the app's download button when Google no longer has the clip. */
    private static void placeBlocker(View blocker, View save, View content, Object session) {
        android.graphics.Rect download = session == null || EventSaver.cloudClipAvailable(session)
                ? null : findButton(content, appString(content.getContext(), DOWNLOAD_LABEL));
        if (download == null) {
            blocker.setVisibility(View.GONE);
            return;
        }
        int[] origin = new int[2];
        ((View) blocker.getParent()).getLocationOnScreen(origin);
        int size = Math.round(download.height() * 1.68f) + 2;
        ViewGroup.LayoutParams params = blocker.getLayoutParams();
        if (params.width != size) {
            params.width = size;
            params.height = size;
            blocker.setLayoutParams(params);
        }
        if (blocker.getBackground() == null) {
            GradientDrawable dim = new GradientDrawable();
            dim.setShape(GradientDrawable.OVAL);
            boolean night = android.graphics.Color.luminance(
                    themeColor(blocker.getContext(), android.R.attr.textColorPrimary)) > 0.5f;
            // The sheet's background, mostly opaque: the button shows faintly, as disabled.
            dim.setColor(night ? 0xB3131318 : 0xB3FFFFFF);
            blocker.setBackground(dim);
        }
        blocker.setX(download.centerX() - origin[0] - size / 2f);
        blocker.setY(download.centerY() - origin[1] - size / 2f);
        blocker.setVisibility(View.VISIBLE);
    }

    /** A button of the sheet's Compose content, by its accessibility label. */
    private static android.graphics.Rect findButton(View view, String label) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.graphics.Rect found = findButton(group.getChildAt(i), label);
                if (found != null) return found;
            }
        }
        android.view.accessibility.AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
        if (provider == null) return null;
        // Compose's virtual ids are small numbers; the child list needs a hidden API, so try ids.
        Integer known = buttonIds.get(label);
        if (known != null) {
            android.graphics.Rect bounds = buttonBounds(provider.createAccessibilityNodeInfo(known), label);
            if (bounds != null) return bounds;
        }
        // A full search is slow: at most every few seconds per label while it is not found.
        long now = android.os.SystemClock.uptimeMillis();
        Long last = lastSearch.get(label);
        if (last != null && now - last < 3000) return null;
        lastSearch.put(label, now);
        for (int id = 0; id < MAX_VIRTUAL_ID; id++) {
            android.graphics.Rect bounds = buttonBounds(provider.createAccessibilityNodeInfo(id), label);
            if (bounds != null) {
                buttonIds.put(label, id);
                return bounds;
            }
        }
        return null;
    }

    private static final int MAX_VIRTUAL_ID = 1500;
    private static final java.util.Map<String, Long> lastSearch = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<String, Integer> buttonIds = new java.util.concurrent.ConcurrentHashMap<>();

    private static android.graphics.Rect buttonBounds(android.view.accessibility.AccessibilityNodeInfo node, String wanted) {
        if (node == null) return null;
        CharSequence label = node.getContentDescription();
        if (label == null || !label.toString().equals(wanted)) return null;
        android.graphics.Rect bounds = new android.graphics.Rect();
        node.getBoundsInScreen(bounds);
        return bounds.isEmpty() ? null : bounds;
    }

    /** The app's download and thumb down button labels, in the app's language. */
    private static final String[] DOWNLOAD_LABEL = {"event_info_download_button_content_description", "Download clip"};
    private static final String[] THUMB_DOWN_LABEL = {"event_info_thumb_down_button_content_description", "Thumb down"};

    /** The app's string (name, English fallback). */
    private static String appString(Context context, String[] label) {
        int id = context.getResources().getIdentifier(label[0], "string", context.getPackageName());
        return id == 0 ? label[1] : context.getString(id);
    }

    /** A round save icon (floppy disk) like the app's download button. */
    private static final class SaveIcon extends View {
        private final android.graphics.Paint fill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint stroke = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        SaveIcon(Context context) {
            super(context);
            int text = themeColor(context, android.R.attr.textColorPrimary);
            // The app's round button color (measured on its details sheet).
            // The camera screens are dark whatever the phone's mode: light text means a dark sheet.
            boolean night = android.graphics.Color.luminance(text) > 0.5f;
            fill.setColor(night ? 0xFF25252E : 0xFFE3E1EC);
            stroke.setColor(text);
            stroke.setStyle(android.graphics.Paint.Style.STROKE);
            stroke.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            stroke.setStrokeJoin(android.graphics.Paint.Join.ROUND);
            setClickable(true);
            android.util.TypedValue ripple = new android.util.TypedValue();
            context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true);
            setForeground(context.getDrawable(ripple.resourceId));
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            float w = getWidth(), c = w / 2f;
            canvas.drawCircle(c, c, c, fill);
            stroke.setStrokeWidth(Math.max(2f, w / 28f));
            // Floppy disk: body with a cut corner, shutter at the top, label at the bottom.
            float s = w * 0.2f;
            android.graphics.Path body = new android.graphics.Path();
            body.moveTo(c - s, c - s);
            body.lineTo(c + s * 0.55f, c - s);
            body.lineTo(c + s, c - s * 0.55f);
            body.lineTo(c + s, c + s);
            body.lineTo(c - s, c + s);
            body.close();
            canvas.drawPath(body, stroke);
            canvas.drawRect(c - s * 0.5f, c - s, c + s * 0.35f, c - s * 0.4f, stroke);
            canvas.drawRect(c - s * 0.6f, c + s * 0.15f, c + s * 0.6f, c + s, stroke);
        }
    }

    /** Copies the private clip into the gallery (Movies), like the app's download. */
    private static void saveToGallery(Context context, File clip, String name, long takenMillis) {
        Context app = context.getApplicationContext();
        Toast.makeText(context, str("morphe_ghome_saving_to_gallery"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Uri uri = null;
            ContentResolver resolver = app.getContentResolver();
            try {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Video.Media.DISPLAY_NAME, name.replaceAll("[\\\\/:*?\"<>|]", "_") + ".mp4");
                values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
                values.put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/Google Home");
                values.put(MediaStore.Video.Media.DATE_TAKEN, takenMillis);
                values.put(MediaStore.Video.Media.IS_PENDING, 1);
                uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IllegalStateException("Gallery insert failed");
                // The clip has no recording time (gallery apps would show the save time): the event's.
                long[] header = movieHeaderTimes(clip);
                byte[] times = header == null ? null : mp4Times(takenMillis, (int) header[1]);
                try (InputStream in = new FileInputStream(clip); OutputStream out = resolver.openOutputStream(uri)) {
                    byte[] buffer = new byte[64 * 1024];
                    long position = 0;
                    int read;
                    while ((read = in.read(buffer)) > 0) {
                        if (times != null) {
                            for (int i = 0; i < times.length; i++) {
                                long at = header[0] + i - position;
                                if (at >= 0 && at < read) buffer[(int) at] = times[i];
                            }
                        }
                        out.write(buffer, 0, read);
                        position += read;
                    }
                }
                values.clear();
                values.put(MediaStore.Video.Media.IS_PENDING, 0);
                resolver.update(uri, values, null, null);
                MAIN.post(() -> Toast.makeText(app, str("morphe_ghome_saved_to_gallery"), Toast.LENGTH_SHORT).show());
            } catch (Exception ex) {
                if (uri != null) resolver.delete(uri, null, null);
                Logger.printInfo(() -> "EventDetails gallery failure", ex);
                MAIN.post(() -> Toast.makeText(app, str("morphe_ghome_save_to_gallery_failed"), Toast.LENGTH_SHORT).show());
            }
        }, "MorpheSaveToGallery").start();
    }

    /** The file offset of the mp4 movie header's creation and modification times, and its version. */
    private static long[] movieHeaderTimes(File clip) {
        try (java.io.RandomAccessFile file = new java.io.RandomAccessFile(clip, "r")) {
            long position = 0, length = file.length();
            while (position + 8 <= length) {
                file.seek(position);
                long size = file.readInt() & 0xFFFFFFFFL;
                int type = file.readInt();
                long header = 8;
                if (size == 1) {
                    size = file.readLong();
                    header = 16;
                } else if (size == 0) {
                    size = length - position;
                }
                if (size < header) return null;
                if (type == 0x6D6F6F76) { // moov: its children
                    long child = position + header, end = position + size;
                    while (child + 8 <= end) {
                        file.seek(child);
                        long childSize = file.readInt() & 0xFFFFFFFFL;
                        int childType = file.readInt();
                        if (childType == 0x6D766864) { // mvhd
                            int version = file.read();
                            return new long[]{child + 12, version};
                        }
                        if (childSize < 8) return null;
                        child += childSize;
                    }
                    return null;
                }
                position += size;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /** Creation and modification times (seconds since 1904, UTC) as stored in an mvhd of that version. */
    private static byte[] mp4Times(long millis, int version) {
        long seconds = millis / 1000 + 2082844800L;
        int width = version == 1 ? 8 : 4;
        byte[] bytes = new byte[width * 2];
        for (int field = 0; field < 2; field++) {
            for (int i = 0; i < width; i++) {
                bytes[field * width + i] = (byte) (seconds >>> (8 * (width - 1 - i)));
            }
        }
        return bytes;
    }

    private static String left(long millis) {
        long hours = TimeUnit.MILLISECONDS.toHours(Math.max(0, millis));
        if (hours >= 24) return str("morphe_ghome_left_days", hours / 24);
        if (hours >= 1) return str("morphe_ghome_left_hours", hours);
        return str("morphe_ghome_left_minutes", millis <= 0 ? 0 : Math.max(1, TimeUnit.MILLISECONDS.toMinutes(millis)));
    }

    private static TextView text(Context context, String value, float size, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(themeColor(context, android.R.attr.textColorPrimary));
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private static int themeColor(Context context, int attr) {
        TypedArray array = context.obtainStyledAttributes(new int[]{attr});
        try {
            return array.getColor(0, 0xFF808080);
        } finally {
            array.recycle();
        }
    }

    private static int dp(Context context, float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
