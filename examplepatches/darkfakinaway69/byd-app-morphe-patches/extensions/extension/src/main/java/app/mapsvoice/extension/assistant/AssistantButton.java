package app.mapsvoice.extension.assistant;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.List;

/**
 * "Assistant button" patch. Maps' own assistant (mic) button opens the BYD Destroyer Assistant: see
 * {@link #assistantScreen} and {@link #prepareOpen}.
 * <p>
 * With the patch's "Extra floating button" option, it is also added to Maps' manifest: Android creates it when Maps
 * starts; it then puts a round
 * button just above Maps' zoom buttons (+ / -) that opens the BYD Destroyer Assistant (its assistant screen). It is
 * the same circle as Maps' settings, speaker and compass buttons (their size, colour, shadow and spacing, read from
 * Maps' settings button), so it follows Maps' day and night look. It shows only while that app is installed, with
 * the app's own spark image. It holds no data.
 * <p>
 * Logcat tag: {@code MapsAssistantButton}.
 */
public final class AssistantButton extends ContentProvider {
    static final String TAG = "MapsAssistantButton";
    /** The BYD Destroyer Assistant. */
    static final String APP = "com.overlay.byd.destroyer.assistant";
    private static final String TAG_VIEW = "app.mapsvoice.assistant.button";

    @Override
    public boolean onCreate() {
        try {
            Context context = getContext();
            Context app = context == null ? null : context.getApplicationContext();
            if (app instanceof Application) ((Application) app).registerActivityLifecycleCallbacks(new Watcher());
        } catch (Throwable error) {
            Log.w(TAG, "start failed", error);
        }
        return true;
    }

    private static final class Watcher implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            try {
                attach(activity);
            } catch (Throwable error) {
                Log.w(TAG, "could not add the button to " + activity, error);
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }

    /** Adds the button to [activity] (it shows only on a screen with Maps' zoom buttons), or refreshes it. */
    private static void attach(Activity activity) {
        if (activity.getClass().getName().startsWith("app.mapsvoice.")) return;   // the patches' own screens
        if (activity.getWindow() == null || activity.getWindow().isFloating()) return;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return;
        FrameLayout parent = (FrameLayout) content;
        View existing = parent.findViewWithTag(TAG_VIEW);
        if (existing instanceof ButtonView) {
            existing.bringToFront();   // Maps may have added its own views since
            ((ButtonView) existing).refresh();
            return;
        }
        ButtonView button = new ButtonView(activity, parent);
        parent.addView(button, new FrameLayout.LayoutParams(0, 0, Gravity.TOP | Gravity.LEFT));
        button.refresh();
    }

    /** The round button. It sits at the top left of Maps' screen and is moved above the zoom buttons. */
    @SuppressLint("ViewConstructor")
    static final class ButtonView extends FrameLayout {
        private final FrameLayout screen;
        private final ImageView icon;
        private final GradientDrawable circle = new GradientDrawable();
        private final Rect zoomRect = new Rect(), circleRect = new Rect(), belowRect = new Rect();
        private final Outline outline = new Outline();
        private View zoomIn, zoomOut, zoom;
        /** Maps' round settings button (the look to copy) and the speaker button under it (the spacing). */
        private View settings, speaker;
        private boolean installed, iconLoaded;
        private int color = Color.WHITE;
        private long sampledAt;
        private final ViewTreeObserver.OnGlobalLayoutListener follow = this::update;

        ButtonView(Context context, FrameLayout screen) {
            super(context);
            this.screen = screen;
            setTag(TAG_VIEW);
            setVisibility(GONE);
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(color);
            // Ripple on press, inside the circle.
            setBackground(new RippleDrawable(ColorStateList.valueOf(0x33808080), circle, null));
            setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            setClipToOutline(true);
            setClickable(true);
            setFocusable(true);
            setContentDescription("Gemini");
            setOnClickListener(v -> open(getContext()));

            icon = new ImageView(context);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            addView(icon, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }

        /** On each return to Maps: is the app (still) installed, and its image. */
        void refresh() {
            installed = isInstalled(getContext());
            if (installed && !iconLoaded) {
                Drawable image = loadIcon(getContext());
                if (image != null) {
                    icon.setImageDrawable(image);
                    iconLoaded = true;
                }
            }
            if (!installed) iconLoaded = false;
            sampledAt = 0;
            update();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            screen.getViewTreeObserver().addOnGlobalLayoutListener(follow);
        }

        @Override
        protected void onDetachedFromWindow() {
            screen.getViewTreeObserver().removeOnGlobalLayoutListener(follow);
            super.onDetachedFromWindow();
        }

        /** Day / night changed: take the settings button's colour again. */
        @Override
        protected void onConfigurationChanged(Configuration newConfig) {
            super.onConfigurationChanged(newConfig);
            sampledAt = 0;
            post(this::update);
        }

        /**
         * Shows the button centred above the zoom buttons (they give its place), as big as Maps' settings button and
         * twice as far from them as the settings button is from the speaker button; or hides it.
         */
        private void update() {
            if (!installed || !findZoom() || !zoom.isShown() || zoom.getWidth() == 0) {
                if (getVisibility() != GONE) setVisibility(GONE);
                return;
            }
            zoom.getDrawingRect(zoomRect);
            screen.offsetDescendantRectToMyCoords(zoom, zoomRect);
            // The same circle as Maps' settings button, and twice the space between it and the speaker button.
            int size = zoomRect.width();
            int gap = Math.round(size * 0.32f);
            float elevation = zoom.getElevation();
            if (settings == null || !settings.isAttachedToWindow()) {
                settings = find("map_buttons_view_settings_button");
                speaker = find("map_buttons_view_mute_container");
            }
            if (settings != null && settings.isShown() && circle(settings, circleRect)) {
                size = circleRect.width();
                elevation = elevationOf(settings);
                if (speaker != null && speaker.isShown() && circle(speaker, belowRect)
                        && belowRect.top > circleRect.bottom) {
                    gap = 2 * (belowRect.top - circleRect.bottom);   // twice Maps' own spacing
                }
            }
            ViewGroup.LayoutParams p = getLayoutParams();
            if (p != null && (p.width != size || p.height != size)) {
                p.width = size;
                p.height = size;
                setLayoutParams(p);
                int pad = Math.round(size * 0.2f);
                icon.setPadding(pad, pad, pad, pad);
            }
            setTranslationX(zoomRect.centerX() - size / 2f);   // centred over the zoom buttons
            setTranslationY(zoomRect.top - gap - size);
            setElevation(Math.max(elevation, dp(2)));
            if (getVisibility() != VISIBLE) setVisibility(VISIBLE);
            matchColor();
        }

        /** Maps' zoom in / zoom out buttons and the pill around both. */
        private boolean findZoom() {
            if (zoom != null && zoom.isAttachedToWindow()) return true;
            zoomIn = find("map_buttons_view_zoom_in");
            zoomOut = find("map_buttons_view_zoom_out");
            if (zoomIn == null || zoomOut == null) return false;
            View c = (View) zoomIn.getParent();
            while (c != null && c != screen && !contains(c, zoomOut)) {
                c = c.getParent() instanceof View ? (View) c.getParent() : null;
            }
            zoom = c == null || c == screen ? null : c;
            if (zoom != null) Log.i(TAG, "above Maps' zoom buttons");
            return zoom != null;
        }

        private View find(String name) {
            Resources res = getResources();
            int id = res.getIdentifier(name, "id", getContext().getPackageName());
            if (id == 0) id = res.getIdentifier(name, "id", "com.google.android.apps.maps");
            return id == 0 ? null : screen.findViewById(id);
        }

        /**
         * The circle [v] shows, in Maps' screen's coordinates: its outline (or its child's, for a container), which
         * leaves out any touch area or shadow room around it.
         */
        private boolean circle(View v, Rect out) {
            View shape = v;
            if (!outlineRect(v, out) && v instanceof ViewGroup && ((ViewGroup) v).getChildCount() > 0) {
                shape = ((ViewGroup) v).getChildAt(0);
                if (!outlineRect(shape, out)) return false;
            } else if (out.isEmpty()) {
                return false;
            }
            screen.offsetDescendantRectToMyCoords(shape, out);
            return out.width() > 0 && Math.abs(out.width() - out.height()) <= Math.max(2, out.width() / 10);
        }

        private boolean outlineRect(View v, Rect out) {
            out.setEmpty();
            try {
                ViewOutlineProvider provider = v.getOutlineProvider();
                if (provider == null || v.getWidth() == 0) return false;
                outline.setEmpty();
                provider.getOutline(v, outline);
                return outline.getRect(out) && !out.isEmpty();
            } catch (Throwable t) {
                return false;
            }
        }

        private static float elevationOf(View v) {
            float e = v.getElevation() + v.getTranslationZ();
            if (e == 0 && v instanceof ViewGroup && ((ViewGroup) v).getChildCount() > 0) {
                View child = ((ViewGroup) v).getChildAt(0);
                e = child.getElevation() + child.getTranslationZ();
            }
            return e;
        }

        private static boolean contains(View ancestor, View view) {
            for (Object p = view.getParent(); p instanceof View; p = ((View) p).getParent()) {
                if (p == ancestor) return true;
            }
            return false;
        }

        /**
         * Maps' button colour (white by day, dark at night), read from a pixel of the settings button's circle above
         * its gear (or of the zoom buttons beside the + sign). At most twice a second, and again after a day / night
         * change.
         */
        private void matchColor() {
            long now = SystemClock.uptimeMillis();
            if (now - sampledAt < 500) return;
            sampledAt = now;
            int sampled = 0;
            if (settings != null && settings.isShown() && outlineRect(settings, circleRect)) {
                // Inside the circle, a tenth down from its top: above the gear.
                sampled = pixelOf(settings, circleRect.centerX(), circleRect.top + circleRect.height() / 10);
            }
            if (Color.alpha(sampled) < 200) {
                sampled = pixelOf(zoom, Math.round(zoom.getWidth() * 0.12f), Math.round(zoom.getHeight() * 0.3f));
            }
            int to;
            if (Color.alpha(sampled) >= 200) {
                to = sampled | 0xFF000000;
            } else {   // nothing drawn there: Android's night mode
                boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;
                to = night ? 0xFF303134 : Color.WHITE;
            }
            if (to != color) {
                color = to;
                circle.setColor(color);
            }
        }

        /** One pixel of [v] as it draws itself, at (x, y) in its own coordinates. */
        private static int pixelOf(View v, int x, int y) {
            try {
                Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(pixel);
                canvas.translate(-x, -y);
                v.draw(canvas);
                int color = pixel.getPixel(0, 0);
                pixel.recycle();
                return color;
            } catch (Throwable t) {
                return 0;
            }
        }

        private int dp(float v) {
            return Math.round(v * getResources().getDisplayMetrics().density);
        }
    }

    static boolean isInstalled(Context context) {
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(APP, 0);
            return info.enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    /** The app's own spark image, or its app icon. */
    static Drawable loadIcon(Context context) {
        PackageManager pm = context.getPackageManager();
        try {
            Resources res = pm.getResourcesForApplication(APP);
            for (String name : new String[]{"ic_gemini_spark", "ic_sparkle"}) {
                int id = res.getIdentifier(name, "drawable", APP);
                if (id != 0) return res.getDrawable(id, null);
            }
        } catch (Throwable error) {
            Log.w(TAG, "no spark image from " + APP, error);
        }
        try {
            return pm.getApplicationIcon(APP);
        } catch (Throwable t) {
            return null;
        }
    }

    // Maps' own assistant (mic) button. Maps shows it only when it finds Google's car assistant
    // (com.google.android.carassistant), and opens that app's voice screen with it. The patch asks here first.

    /**
     * Injection point: the screen Maps' assistant button opens (Maps' own lookup, 26.10: gsv.o()). The BYD Destroyer
     * Assistant's assistant screen while that app is installed, so Maps shows its button and opens it; null otherwise,
     * and Maps looks for Google's assistant as before.
     */
    public static ComponentName assistantScreen(Context context) {
        try {
            if (context == null || !isInstalled(context)) return null;
            PackageManager pm = context.getPackageManager();
            List<ResolveInfo> found = pm.queryIntentActivities(new Intent(Intent.ACTION_ASSIST).setPackage(APP), 0);
            if (found != null && !found.isEmpty() && found.get(0).activityInfo != null) {
                return new ComponentName(APP, found.get(0).activityInfo.name);
            }
            Intent launch = pm.getLaunchIntentForPackage(APP);
            return launch == null ? null : launch.getComponent();
        } catch (Throwable error) {
            Log.w(TAG, "assistant screen lookup failed", error);
            return null;
        }
    }

    private static volatile Boolean geminiLogged;

    /**
     * Injection point: Maps' check for Gemini's car screen (26.10: gzi.e()), which gives its assistant button Gemini's
     * look (Maps' own Gemini logo and listening animation). True while the assistant app is installed; false and Maps
     * checks for Google's Gemini as before.
     */
    public static boolean geminiButton() {
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            boolean yes = context != null && isInstalled(context);
            if (geminiLogged == null || geminiLogged != yes) {
                geminiLogged = yes;
                Log.i(TAG, yes ? "Maps' assistant button: Gemini look (" + APP + " installed)"
                        : "Maps' assistant button: Maps' own check (" + APP + " not installed)");
            }
            return yes;
        } catch (Throwable error) {
            return false;
        }
    }

    /**
     * Injection point: Maps is about to open the screen above from its assistant button (an intent with only that
     * screen set). It opens as the assistant: the action the car's assistant key sends.
     */
    public static void prepareOpen(Intent intent) {
        try {
            if (intent == null || intent.getComponent() == null) return;
            if (!APP.equals(intent.getComponent().getPackageName())) return;
            if (intent.getAction() == null) intent.setAction(Intent.ACTION_ASSIST);
            Log.i(TAG, "Maps' assistant button opens " + intent.getComponent().flattenToShortString());
        } catch (Throwable error) {
            Log.w(TAG, "could not prepare the assistant screen", error);
        }
    }

    /** Opens the assistant's screen, like the car's assistant button does; its app screen if that fails. */
    static void open(Context context) {
        try {
            context.startActivity(new Intent(Intent.ACTION_ASSIST).setPackage(APP)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return;
        } catch (Throwable error) {
            Log.w(TAG, "assistant screen did not open", error);
        }
        try {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(APP);
            if (launch != null) context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable error) {
            Log.w(TAG, "could not open " + APP, error);
        }
    }

    // A starter only: no data.

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
