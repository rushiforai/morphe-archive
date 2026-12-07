package app.morphe.extension.ghome.events;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.ghome.settings.Settings;
import app.morphe.extension.shared.Logger;

/**
 * Shows each event's save status on its thumbnail in the camera's event list:  two round icons, one for the
 * event (details and snapshots), one for its video, with a progress ring while it downloads.
 */
@SuppressWarnings("unused")
public final class EventMarker {
    private static final String TAG = "morphe_save_status";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The status views shown for each session, to update them live. */
    private static final Map<String, WeakReference<LinearLayout>> shown = new ConcurrentHashMap<>();

    /** The static method (row item) -> Session as "class,method". Modified during patching. */
    private static String sessionGetter() {
        return "";
    }

    private static java.lang.reflect.Method getter;

    private static Object session(Object item) throws Exception {
        if (item == null) return null;
        if (getter == null) {
            String[] names = sessionGetter().split(",");
            for (java.lang.reflect.Method method : Class.forName(names[0], true, item.getClass().getClassLoader()).getDeclaredMethods()) {
                if (method.getName().equals(names[1]) && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0].isInstance(item)) {
                    method.setAccessible(true);
                    getter = method;
                }
            }
            if (getter == null) return null;
        }
        return getter.invoke(null, item);
    }

    /** Injection point. Called when the event list shows an item in a row. */
    public static void bind(Object holder, Object rowItem) {
        try {
            Object session = session(rowItem);
            View item = itemView(holder);
            if (item == null) return;
            int cardId = item.getResources().getIdentifier("thumbnail_card", "id", item.getContext().getPackageName());
            View card = cardId == 0 ? null : item.findViewById(cardId);
            if (!(card instanceof FrameLayout)) return;
            FrameLayout frame = (FrameLayout) card;
            LinearLayout panel = frame.findViewWithTag(TAG);
            if (panel == null) {
                panel = panel(frame.getContext());
                panel.setVisibility(View.INVISIBLE);
                frame.addView(panel);
            }
            String sessionId = session == null ? null : EventSaver.sessionId(session);
            panel.setContentDescription(sessionId);
            if (sessionId != null) shown.put(sessionId, new WeakReference<>(panel));
            render(panel, sessionId);
            showSavedThumbnail(frame, sessionId != null && LocalRows.isLocal(sessionId) ? sessionId : null);
            showSource(frame, sessionId == null ? 0 : LocalRows.isLocal(sessionId) ? 2 : 1);
        } catch (Exception ex) {
            Logger.printException(() -> "EventMarker failure", ex);
        }
    }

    /** The root view of a shown event row: the camera screen. Main thread. */
    static View anyRowRoot() {
        View attached = null;
        for (WeakReference<LinearLayout> reference : shown.values()) {
            LinearLayout panel = reference.get();
            if (panel == null || !panel.isAttachedToWindow()) continue;
            // A screen in the back stack is attached but not shown.
            if (panel.isShown()) return panel.getRootView();
            if (attached == null) attached = panel.getRootView();
        }
        return attached;
    }

    /** Updates the session's row, if shown. Any thread. */
    static void refresh(String sessionId) {
        WeakReference<LinearLayout> reference = shown.get(sessionId);
        if (reference == null) return;
        MAIN.post(() -> {
            LinearLayout panel = reference.get();
            if (panel != null && panel.isAttachedToWindow() && sessionId.contentEquals(panel.getContentDescription() == null ? "" : panel.getContentDescription())) {
                render(panel, sessionId);
            }
        });
    }

    private static void render(LinearLayout panel, String sessionId) {
        StatusIcon eventIcon = (StatusIcon) panel.getChildAt(0);
        StatusIcon videoIcon = (StatusIcon) panel.getChildAt(1);

        SaveStatus.State event = SaveStatus.State.NONE;
        SaveStatus.State video = SaveStatus.State.NONE;
        int progress = -1;
        SavedEvent saved = sessionId == null ? null : EventStore.cached(sessionId);
        SaveStatus status = sessionId == null ? null : SaveStatus.peek(sessionId);
        if (status != null) {
            event = status.event;
            video = status.video;
            progress = status.videoProgress;
        }
        if (saved != null) {
            if (event == SaveStatus.State.NONE) event = SaveStatus.State.DONE;
            if (saved.videoUri != null) video = SaveStatus.State.DONE;
        }
        if (sessionId == null || !Settings.SHOW_SAVED_EVENTS.get() || event == SaveStatus.State.NONE) {
            panel.animate().cancel();
            panel.setVisibility(View.INVISIBLE);
            return;
        }
        boolean wasHidden = panel.getVisibility() != View.VISIBLE;
        panel.setVisibility(View.VISIBLE);
        eventIcon.set(event, -1);
        videoIcon.setVisibility(video == SaveStatus.State.NONE ? View.INVISIBLE : View.VISIBLE);
        videoIcon.set(video, progress);
        // Tap a failed video to try again, or one waiting for Wi-Fi to download it now.
        // Other taps go to the event as usual.
        if (video == SaveStatus.State.FAILED || video == SaveStatus.State.PAUSED) {
            videoIcon.setOnClickListener(v -> EventSaver.retryVideo(sessionId));
        } else {
            videoIcon.setOnClickListener(null);
            videoIcon.setClickable(false);
        }
        if (wasHidden && panel.isAttachedToWindow()) {
            panel.setAlpha(0f);
            panel.animate().alpha(1f).setDuration(250).start();
        }
    }

    /** Local events have no Google thumbnail: show the saved snapshot. */
    private static void showSavedThumbnail(FrameLayout frame, String sessionId) {
        android.widget.ImageView image = null;
        for (int i = 0; i < frame.getChildCount() && image == null; i++) {
            if (frame.getChildAt(i) instanceof android.widget.ImageView) image = (android.widget.ImageView) frame.getChildAt(i);
        }
        if (image == null) return;
        // Rows are reused: only a row still showing this local event keeps its saved thumbnail.
        SavedEvent event = sessionId == null ? null : EventStore.cached(sessionId);
        if (event != null) showImage(image, event);
        else forgetImage(image);
    }

    static void forgetImage(android.widget.ImageView target) {
        target.setTag(TAG.hashCode(), null);
        target.setTag(IMAGE_TAG, null);
    }

    /** The saved image a view shows, kept while the view still shows the event (IMAGE_TAG). */
    private static final int IMAGE_TAG = (TAG + "_image").hashCode();
    private static final int KEEPER_TAG = (TAG + "_keeper").hashCode();

    /** Shows the event's saved image, and keeps it when the app's image loader replaces it. */
    static void showImage(android.widget.ImageView target, SavedEvent event) {
        target.setTag(TAG.hashCode(), event.sessionId);
        if (target.getTag(KEEPER_TAG) == null) {
            target.setTag(KEEPER_TAG, Boolean.TRUE);
            // The loader sets its placeholder or error image after a bind, and again when the app
            // comes back to the front.
            target.getViewTreeObserver().addOnPreDrawListener(() -> {
                Object kept = target.getTag(IMAGE_TAG);
                if (kept instanceof android.graphics.drawable.Drawable && target.getDrawable() != kept) {
                    target.setImageDrawable((android.graphics.drawable.Drawable) kept);
                }
                return true;
            });
        }
        new Thread(() -> {
            java.io.File file = event.image();
            if (!file.isFile()) return;
            android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
            options.inSampleSize = 2;
            android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(file.getPath(), options);
            if (bitmap == null) return;
            MAIN.post(() -> {
                if (!event.sessionId.equals(target.getTag(TAG.hashCode()))) return;
                android.graphics.drawable.Drawable drawable =
                        new android.graphics.drawable.BitmapDrawable(target.getResources(), bitmap);
                target.setTag(IMAGE_TAG, drawable);
                target.setImageDrawable(drawable);
            });
        }, "MorpheThumbnail").start();
    }

    /** Where the row's event comes from: 1 Google (cloud), 2 only this device (phone). 0 hides it. */
    private static void showSource(FrameLayout frame, int source) {
        String tag = TAG + "_source";
        SourceIcon icon = frame.findViewWithTag(tag);
        if (icon == null) {
            if (source == 0) return;
            Context context = frame.getContext();
            icon = new SourceIcon(context);
            icon.setTag(tag);
            int size = dp(context, 20);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.START);
            int margin = dp(context, 3);
            params.setMargins(margin, margin, margin, margin);
            frame.addView(icon, params);
        }
        icon.setVisibility(source == 0 ? View.GONE : View.VISIBLE);
        icon.setSource(source);
        icon.setContentDescription(str(source == 2 ? "morphe_ghome_source_device" : "morphe_ghome_source_google"));
    }

    /** A round icon: a cloud (Google) or a phone (this device only). */
    private static final class SourceIcon extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private int source;

        SourceIcon(Context context) {
            super(context);
        }

        void setSource(int source) {
            if (this.source != source) {
                this.source = source;
                invalidate();
            }
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            float w = getWidth(), c = w / 2f;
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(source == 2 ? 0xFFF57C00 : 0xFF1A73E8);
            canvas.drawCircle(c, c, c, paint);
            paint.setColor(0xFFFFFFFF);
            if (source == 2) {
                // Phone.
                float pw = w * 0.17f, ph = w * 0.28f;
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(w * 0.08f);
                canvas.drawRoundRect(c - pw, c - ph, c + pw, c + ph, w * 0.06f, w * 0.06f, paint);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                canvas.drawCircle(c, c + ph * 0.62f, w * 0.04f, paint);
            } else {
                // Cloud.
                float r = w * 0.12f, y = c + w * 0.05f;
                canvas.drawCircle(c - r * 1.1f, y, r, paint);
                canvas.drawCircle(c + r * 1.1f, y, r, paint);
                canvas.drawCircle(c, y - r * 0.7f, r * 1.3f, paint);
                canvas.drawRect(c - r * 1.1f, y - r * 0.2f, c + r * 1.1f, y + r, paint);
            }
        }
    }

    private static LinearLayout panel(Context context) {
        LinearLayout panel = new LinearLayout(context);
        panel.setTag(TAG);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        int margin = dp(context, 3);
        params.setMargins(margin, margin, margin, margin);
        panel.setLayoutParams(params);
        int size = dp(context, 20);
        for (boolean video : new boolean[]{false, true}) {
            StatusIcon icon = new StatusIcon(context, video);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(size, size);
            iconParams.setMarginStart(dp(context, 2));
            panel.addView(icon, iconParams);
        }
        return panel;
    }

    private static int dp(Context context, float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** RecyclerView.ViewHolder's item view: its first public final View field. */
    private static View itemView(Object holder) throws IllegalAccessException {
        for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() == View.class && java.lang.reflect.Modifier.isPublic(field.getModifiers())
                        && java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                    return (View) field.get(holder);
                }
            }
        }
        return null;
    }
}
