package app.southstar21.extension.pinterest.bar;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.pinterest.BuildConfig;
import app.southstar21.extension.pinterest.Res;
import app.southstar21.extension.shared.bar.BarApp;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.menu.MenuApp;
import app.southstar21.extension.shared.menu.MenuCommunity;
import app.southstar21.extension.shared.settings.ColorMath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Pinterest, as the bar kit and the settings menu know it. */
public final class PinterestApp extends BarApp {
    public static final PinterestApp INSTANCE = new PinterestApp();
    /** No Compatibility page: no other bundle has settings for Pinterest. */
    public static final MenuApp MENU = new MenuApp(INSTANCE, BuildConfig.PATCHES_VERSION) {
        @Override
        protected CommunityApp community() {
            return new MenuCommunity(this, "pinterest");
        }

        /** Everything the bar offers works here but one: with the docked bar there's nothing to shrink. */
        @Override
        public String withoutEffect(Context context, Setting setting) {
            boolean shrinks = BarSettings.SCROLL_ACTION.get() == BarSettings.SCROLL_SHRINK;
            return setting == BarSettings.SHRINK_ON_SCROLL && BarSettings.SHRINK_ON_SCROLL.get() && shrinks && !BarSettings.floats()
                    ? "The docked bar stays as it is while you scroll." : null;
        }
    };

    /** The tabs of the bar last seen; which there are differs from one account to the next. */
    static List<PinterestBar.Kind> kinds = Arrays.asList(PinterestBar.Kind.HOME, PinterestBar.Kind.SEARCH,
            PinterestBar.Kind.PROFILE);

    private static final String LAST_TABS = "last_tabs";
    /** After NOTIFICATIONS, for an account that has its Inbox there. */
    private static final String INBOX = "+inbox";

    private PinterestApp() {
    }

    /** Keeps what the bar had, for the next start. Null for tabs that can't be known before Pinterest makes them. */
    static void keep(Context context, List<PinterestBar.Kind> tabs, boolean inbox) {
        String now = tabs == null ? "" : write(tabs, inbox);
        if (now.equals(kept)) return;
        kept = now;
        INSTANCE.state(context.getApplicationContext()).edit().putString(LAST_TABS, now).apply();
    }

    private static String kept;

    /** The last start's tabs, with Pinterest's own icons and names; empty if there was none. */
    static List<BarTab> lastTabs(Context context) {
        kept = INSTANCE.state(context.getApplicationContext()).getString(LAST_TABS, "");
        List<PinterestBar.Kind> last = read(kept);
        if (last.isEmpty()) return new ArrayList<>();
        kinds = last;
        List<BarTab> tabs = TabIcons.preview(context, last, kept.contains(INBOX));
        return tabs.size() == last.size() ? tabs : new ArrayList<>();
    }

    static String write(List<PinterestBar.Kind> tabs, boolean inbox) {
        StringBuilder out = new StringBuilder();
        for (PinterestBar.Kind kind : tabs) {
            if (out.length() > 0) out.append(',');
            out.append(kind.name());
            if (inbox && kind == PinterestBar.Kind.NOTIFICATIONS) out.append(INBOX);
        }
        return out.toString();
    }

    /** Empty for anything that isn't a bar of ours: another version may have written it. */
    static List<PinterestBar.Kind> read(String tabs) {
        List<PinterestBar.Kind> out = new ArrayList<>();
        for (String one : tabs.replace(INBOX, "").split(",")) {
            PinterestBar.Kind kind = null;
            for (PinterestBar.Kind k : PinterestBar.Kind.values()) if (k.name().equals(one)) kind = k;
            if (kind == null || out.contains(kind)) return new ArrayList<>();
            out.add(kind);
        }
        return out.size() < 2 || out.size() > 6 ? new ArrayList<>() : out;
    }

    @Override
    public String name() {
        return "Pinterest";
    }

    @Override
    public char codeLetter() {
        return 'P';
    }

    @Override
    public List<BarTab> previewTabs(Activity activity) {
        return TabIcons.preview(activity, kinds, false);
    }

    /** What Pinterest's pages stand on, 0 while it isn't known. */
    private static volatile int page;

    /** Its themes differ: most are black at night, some a dark grey. */
    static boolean readPage(Context context) {
        int now = Res.themeColor(context, "sema_color_background_default");
        if (now == page) return false;
        page = now;
        return true;
    }

    /** Not the one from before a change between light and dark, until the new one is read. */
    @Override
    public int page(boolean dark) {
        int now = page;
        return Color.alpha(now) == 255 && ColorMath.luminance(now) < 0.5f == dark ? now : 0;
    }

    /** Pinterest's red. */
    @Override
    public int badgeColor(boolean dark) {
        return 0xFFE60023;
    }

    /** Its sheets and alerts have a container each that is always there, empty while none is open. */
    @Override
    public boolean isSheet(View view) {
        if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() == 0) return false;
        String name = view.getClass().getSimpleName();
        return name.equals("ModalContainer") || name.equals("AlertContainer");
    }
}
