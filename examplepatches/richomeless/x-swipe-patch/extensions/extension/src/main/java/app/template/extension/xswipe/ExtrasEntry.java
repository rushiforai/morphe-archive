package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * The "Extras" row of the side drawer. It opens Piko's settings activity directly on this bundle's
 * section, and hides that section from Piko's own root list. Everything is guarded: on any surprise
 * the section simply stays where Piko draws it.
 */
public final class ExtrasEntry {
    private ExtrasEntry() { }

    private static final String TITLE = "Extras";
    private static final String EXTRA = "xs_extras";
    private static final String ACTIVITY = "app.morphe.extension.newx.settings.NewXSettingsActivity";
    private static final String SETTINGS = "app.morphe.extension.crimera.settings.";

    private static boolean installed;
    private static Object click;
    /** Set once the drawer really drew Extras; until then Piko's list keeps the section. */
    private static volatile boolean shown;

    // ---------------------------------------------------------------- drawer row (called from smali)

    public static String title() {
        return TITLE;
    }

    public static int iconId() {
        return id("xs_ic_glow");
    }

    /** True for the drawer's own Settings row. */
    public static boolean isSettingsRow(Object icon) {
        if (icon == null || iconId() == 0) return false;
        // The resource id may live in a superclass of the icon.
        for (Class<?> type = icon.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != int.class || Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    String name = context().getResources().getResourceEntryName(field.getInt(icon));
                    if ("ic_vector_settings_stroke".equals(name)) {
                        shown = true;
                        install();
                        return true;
                    }
                } catch (Throwable ignored) {
                    // not a resource id
                }
            }
        }
        return false;
    }

    /** A kotlin Function0, built through a proxy so this extension needs no Kotlin stubs. */
    public static Object click() {
        if (click == null) {
            try {
                Class<?> function = Class.forName("kotlin.jvm.functions.Function0");
                click = Proxy.newProxyInstance(function.getClassLoader(), new Class<?>[]{function},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) {
                                String name = method.getName();
                                if ("invoke".equals(name)) open();
                                else if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                                else if ("equals".equals(name)) return proxy == args[0];
                                else if ("toString".equals(name)) return TITLE;
                                return null;
                            }
                        });
            } catch (Throwable t) {
                log(t);
            }
        }
        return click;
    }

    private static void open() {
        try {
            install();
            Context context = context();
            Intent intent = new Intent();
            intent.setClassName(context, ACTIVITY);
            intent.putExtra(EXTRA, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            log(t);
        }
    }

    // ---------------------------------------------------------------- settings screen

    static void install() {
        if (installed || Build.VERSION.SDK_INT < 26) return;
        try {
            Context app = context().getApplicationContext();
            ((Application) app).registerActivityLifecycleCallbacks(new Activities());
            installed = true;
        } catch (Throwable t) {
            log(t);
        }
    }

    private static final class Activities implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(final Activity activity, Bundle state) {
            if (!ACTIVITY.equals(activity.getClass().getName())) return;
            activity.getFragmentManager().registerFragmentLifecycleCallbacks(
                    new FragmentManager.FragmentLifecycleCallbacks() {
                        @Override
                        public void onFragmentStarted(FragmentManager manager, Fragment fragment) {
                            adjust(activity, manager, fragment);
                        }

                        @Override
                        public void onFragmentResumed(FragmentManager manager, Fragment fragment) {
                            footer(activity, fragment);
                        }
                    }, false);
        }

        @Override public void onActivityStarted(Activity a) { }
        @Override public void onActivityResumed(Activity a) { }
        @Override public void onActivityPaused(Activity a) { }
        @Override public void onActivityStopped(Activity a) { }
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
        @Override public void onActivityDestroyed(Activity a) { }
    }

    private static void adjust(final Activity activity, final FragmentManager manager, final Fragment fragment) {
        try {
            if (!(fragment instanceof PreferenceFragment)) return;
            PreferenceFragment screen = (PreferenceFragment) fragment;
            Bundle args = fragment.getArguments();
            boolean root = args == null || args.getString("group_id") == null;
            if (!root) {
                customize(activity, screen.getPreferenceScreen(), args.getString("group_id"));
            } else if (activity.getIntent().getBooleanExtra(EXTRA, false)) {
                final Fragment ours = extrasFragment(fragment.getClass());
                final int container = fragment.getId();
                activity.getWindow().getDecorView().post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            manager.beginTransaction().replace(container, ours).commitAllowingStateLoss();
                        } catch (Throwable t) {
                            log(t);
                        }
                    }
                });
            } else if (shown) {
                remove(screen.getPreferenceScreen(), TITLE);
            }
        } catch (Throwable t) {
            log(t);
        }
    }

    private static Fragment extrasFragment(Class<?> fragmentClass) throws Exception {
        Object group = Class.forName(SETTINGS + "SettingsRegistry")
                .getMethod("getGroup", String.class).invoke(null, SwipeSettings.CATEGORY);
        Method forGroup = fragmentClass.getDeclaredMethod("forGroup",
                Class.forName(SETTINGS + "SettingsNode$Group"));
        forGroup.setAccessible(true);
        return (Fragment) forGroup.invoke(null, group);
    }

    private static final String RESTART_KEY = "xs_restart";
    private static final String FOOTER_TAG = "xs_footer";
    private static final String GITHUB = "https://github.com/richomeless";
    /** The settings container id of Piko's activity. */
    private static final int CONTAINER_ID = 0x00f00001;

    /** Filled in by the patch with the version of this bundle. */
    public static String version() {
        return "";
    }

    private static void customize(Activity activity, PreferenceGroup screen, String groupId) {
        if (SwipeSettings.CATEGORY.equals(groupId)) {
            appIconRow(screen);
        } else if ((SwipeSettings.CATEGORY + ".timeline").equals(groupId)) {
            restartRow(activity, screen);
        }
    }

    /** Piko draws icons only on its navigation rows, so the App icon action moves into one. */
    private static void appIconRow(PreferenceGroup screen) {
        for (int i = 0; i < screen.getPreferenceCount(); i++) {
            Preference old = screen.getPreference(i);
            if (!"App icon".contentEquals(String.valueOf(old.getTitle()))) continue;
            Preference row = pikoRow(screen.getContext(), "Navigation");
            if (row == null || row.getClass() == old.getClass()) return;
            row.setKey(old.getKey());
            row.setOrder(old.getOrder());
            row.setTitle(old.getTitle());
            row.setSummary(old.getSummary());
            row.setPersistent(false);
            row.setIcon(id("xs_ic_app_icon"));
            row.setOnPreferenceClickListener(old.getOnPreferenceClickListener());
            screen.removePreference(old);
            screen.addPreference(row);
            return;
        }
    }

    private static void restartRow(final Activity activity, PreferenceGroup screen) {
        if (screen.findPreference(RESTART_KEY) != null) return;
        Preference row = pikoRow(screen.getContext(), "Action");
        if (row == null) row = new Preference(screen.getContext());
        row.setKey(RESTART_KEY);
        row.setOrder(1000);
        row.setPersistent(false);
        row.setTitle("Restart X");
        row.setSummary("Close X and open it again");
        row.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference preference) {
                restart(activity);
                return true;
            }
        });
        screen.addPreference(row);
    }

    private static Preference pikoRow(Context context, String kind) {
        try {
            java.lang.reflect.Constructor<?> constructor = Class
                    .forName(SETTINGS + "PikoPreferenceStyle$" + kind)
                    .getDeclaredConstructor(Context.class);
            constructor.setAccessible(true);
            return (Preference) constructor.newInstance(context);
        } catch (Throwable t) {
            log(t);
            return null;
        }
    }

    private static void restart(Activity activity) {
        try {
            String name = activity.getPackageName();
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(name);
            Intent intent = Intent.makeRestartActivityTask(launch.getComponent());
            intent.setPackage(name);
            activity.startActivity(intent);
            Runtime.getRuntime().exit(0);
        } catch (Throwable t) {
            log(t);
        }
    }

    /** Version and author under the Extras screen, styled after Piko's own version line. */
    private static void footer(final Activity activity, Fragment fragment) {
        try {
            View container = activity.findViewById(CONTAINER_ID);
            if (container == null) return;
            ViewGroup root = (ViewGroup) container.getParent();
            Bundle args = fragment.getArguments();
            boolean visible = args != null && SwipeSettings.CATEGORY.equals(args.getString("group_id"));
            View footer = root.findViewWithTag(FOOTER_TAG);
            if (footer == null) {
                if (!visible) return;
                TextView piko = null;
                for (int i = 0; i < root.getChildCount(); i++) {
                    if (root.getChildAt(i) instanceof TextView) piko = (TextView) root.getChildAt(i);
                }
                LinearLayout lines = new LinearLayout(activity);
                lines.setOrientation(LinearLayout.VERTICAL);
                lines.setGravity(Gravity.CENTER_HORIZONTAL);
                lines.setTag(FOOTER_TAG);

                String version = version();
                lines.addView(line(activity, piko,
                        version.isEmpty() ? "X Swipe Patches" : "X Swipe Patches " + version, 12, 4));

                TextView author = line(activity, piko, "richomeless", 4, 24);
                author.setPaintFlags(author.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
                author.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        try {
                            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB)));
                        } catch (Throwable t) {
                            log(t);
                        }
                    }
                });
                lines.addView(author, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                root.addView(lines, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                footer = lines;
            }
            footer.setVisibility(visible ? View.VISIBLE : View.GONE);
        } catch (Throwable t) {
            log(t);
        }
    }

    private static TextView line(Context context, TextView like, String text, int top, int bottom) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView view = new TextView(context);
        view.setText(text);
        view.setGravity(Gravity.CENTER);
        view.setPadding((int) (24 * density), (int) (top * density), (int) (24 * density), (int) (bottom * density));
        if (like != null) {
            view.setTextColor(like.getTextColors());
            view.setTypeface(like.getTypeface());
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, like.getTextSize());
        }
        return view;
    }

    private static void remove(PreferenceGroup group, String title) {
        for (int i = group.getPreferenceCount() - 1; i >= 0; i--) {
            Preference preference = group.getPreference(i);
            if (title.equals(String.valueOf(preference.getTitle()))) group.removePreference(preference);
            else if (preference instanceof PreferenceGroup) remove((PreferenceGroup) preference, title);
        }
    }

    // ---------------------------------------------------------------- shared

    private static Context context() throws Exception {
        return (Context) Class.forName("app.morphe.extension.shared.Utils").getMethod("getContext").invoke(null);
    }

    private static int id(String drawable) {
        try {
            Context context = context();
            return context.getResources().getIdentifier(drawable, "drawable", context.getPackageName());
        } catch (Throwable t) {
            return 0;
        }
    }

    private static void log(Throwable t) {
        android.util.Log.d("XSwipe", "extras: " + t);
    }
}
