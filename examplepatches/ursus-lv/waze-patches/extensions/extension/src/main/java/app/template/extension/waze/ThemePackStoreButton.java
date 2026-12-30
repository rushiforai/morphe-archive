package app.template.extension.waze;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The "Store theme" button on Waze's theme pages, which are web pages. It is hidden in the catalog of
 * themes, which opens a theme in the same web view.
 *
 * It saves every item of the pack. The page gets the list of them from Waze's server when
 * it opens, and keeps it in the state of its React components, where it is read here. The page also
 * holds the user's login, which is not touched.
 *
 * Reflection is used because most of these names are minified and differ between Waze versions. The
 * patches write the ones of the patched version into {@link WazeNames}.
 */
@SuppressWarnings("unused")
public final class ThemePackStoreButton {
    private static final String TAG = ThemePacks.TAG;
    private static final String STORE = "Store theme";
    private static final int CHECK_INTERVAL = 300;

    /** The address of a theme, and not of the catalog. */
    private static final Pattern THEME_PAGE = Pattern.compile("/(theme|car)-campaign/[^/?#]+");

    private static WeakReference<FrameLayout> currentView = new WeakReference<>(null);
    private static WeakReference<Object> currentFragment = new WeakReference<>(null);

    /** Returns the name of the pack that the page shows, and its items. Null if there is none. */
    private static final String READ_PACK = "(function () {\n"
            + "var root = document.getElementById('copilot-root');\n"
            + "if (!root) return null;\n"
            + "var name = Object.keys(root).filter(function (key) {\n"
            + "return key.indexOf('__reactFiber$') === 0;\n"
            + "})[0];\n"
            + "var path = location.pathname.split('/');\n"
            + "function shown(campaign) {\n"
            + "return campaign && campaign.id && path.indexOf(String(campaign.id)) >= 0;\n"
            + "}\n"
            + "function find(fiber) {\n"
            + "var waiting = [fiber];\n"
            + "for (var steps = 0; waiting.length && steps < 20000; steps++) {\n"
            + "var current = waiting.pop();\n"
            + "var value = current.memoizedProps && current.memoizedProps.value;\n"
            + "if (value && typeof value === 'object') {\n"
            + "if (shown(value.themeCampaign)) return value.themeCampaign;\n"
            + "if (shown(value.carCampaign)) return value.carCampaign;\n"
            + "}\n"
            + "if (current.sibling) waiting.push(current.sibling);\n"
            + "if (current.child) waiting.push(current.child);\n"
            + "}\n"
            + "return null;\n"
            + "}\n"
            + "var fiber = name && root[name];\n"
            + "var campaign = fiber && (find(fiber) || fiber.alternate && find(fiber.alternate));\n"
            + "if (!campaign) return null;\n"
            + "var items = [];\n"
            + "function add(type, key, item, character) {\n"
            + "if (key) items.push({ type: type, key: String(key), title: item.title || '', character: character });\n"
            + "}\n"
            + "(campaign.characters || [campaign]).forEach(function (character) {\n"
            + "var owner = character.characterName || '';\n"
            + "(character.cars || []).forEach(function (car) { add('car', car.carName, car, owner); });\n"
            + "(character.moods || []).forEach(function (mood) { add('mood', mood.moodName, mood, owner); });\n"
            + "(character.voices || []).forEach(function (voice) { add('voice', voice.voiceId, voice, owner); });\n"
            + "});\n"
            + "return { name: campaign.name || campaign.title || '', items: items, page: campaign };\n"
            + "})()";

    private static WeakReference<TextView> storeButton = new WeakReference<>(null);
    private static boolean storing;

    private ThemePackStoreButton() {
    }

    /** Called by the patch with the view that shows the theme pages, when Waze creates it. */
    public static void add(FrameLayout webView, Object fragment) {
        try {
            currentView = new WeakReference<>(webView);
            currentFragment = new WeakReference<>(fragment);

            storing = false;

            Context context = webView.getContext();
            TextView button = button(context);
            storeButton = new WeakReference<>(button);
            // Keeps the button above the page, also if Waze adds the page later.
            button.setElevation(dp(context, 6));

            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            int margin = dp(context, 12);
            layout.setMargins(margin, margin, margin, margin);
            button.setVisibility(View.GONE);
            button.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                private final Runnable check = new Runnable() {
                    @Override
                    public void run() {
                        showOnThemes(webView, button);
                        button.postDelayed(this, CHECK_INTERVAL);
                    }
                };

                @Override
                public void onViewAttachedToWindow(View view) {
                    view.removeCallbacks(check);
                    view.post(check);
                }

                @Override
                public void onViewDetachedFromWindow(View view) {
                    view.removeCallbacks(check);
                }
            });
            webView.addView(button, layout);
        } catch (Throwable t) {
            Log.e(TAG, "could not add the Store theme button", t);
        }
    }

    /** The page changes its address without a new load, which Waze is not told about. */
    private static void showOnThemes(FrameLayout parent, TextView button) {
        WebView page = findWebView(parent);
        String address = page == null ? null : page.getUrl();
        boolean theme = address != null && THEME_PAGE.matcher(address).find();
        int visibility = theme ? View.VISIBLE : View.GONE;
        if (button.getVisibility() != visibility) button.setVisibility(visibility);
    }

    private static TextView button(Context context) {
        TextView button = new TextView(context);
        button.setText(STORE);
        button.setTextColor(Color.WHITE);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(context, 48));
        button.setPadding(dp(context, 20), 0, dp(context, 20), 0);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xFF0075E3);
        shape.setCornerRadius(dp(context, 24));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), shape, null));
        button.setOnClickListener(view -> store());
        return button;
    }

    private static void store() {
        if (storing) return;
        WebView webView = findWebView(currentView.get());
        if (webView == null) {
            ThemePacks.toast("The page is not loaded yet");
            return;
        }
        storing = true;
        webView.evaluateJavascript(READ_PACK, answer -> {
            try {
                store(answer);
            } catch (Throwable t) {
                Log.e(TAG, "Could not read the items of the page", t);
                ThemePacks.toast("Could not read the items of this page");
                storing = false;
            }
        });
    }

    private static void store(String answer) throws JSONException {
        List<ThemePacks.Request> requests = new ArrayList<>();
        JSONObject pack = answer == null || answer.equals("null") ? null : new JSONObject(answer);
        JSONArray items = pack == null ? new JSONArray() : pack.getJSONArray("items");
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            requests.add(new ThemePacks.Request(item.getString("type"), item.getString("key"),
                    item.optString("title"), item.optString("character")));
        }
        if (requests.isEmpty()) {
            ThemePacks.toast("No theme found on this page. Open a theme and wait until it is shown.");
            storing = false;
            return;
        }
        String name = pack.optString("name").trim();
        // Another page can be open by the time it is done.
        TextView button = storeButton.get();
        ThemePacks.save(name.isEmpty() ? title() : name, requests, pack.optJSONObject("page"), (done, total) -> {
            if (button != null) button.setText(done + " of " + total);
        }, () -> {
            if (button != null) button.setText(STORE);
            if (button == storeButton.get()) storing = false;
        });
    }

    private static WebView findWebView(View view) {
        if (view instanceof WebView) return (WebView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                WebView found = findWebView(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The title that Waze shows above the page. */
    private static String title() {
        try {
            Method viewModel = currentFragment.get().getClass()
                    .getDeclaredMethod(WazeNames.get("ThemeFragment.viewModel"));
            viewModel.setAccessible(true);
            Object state = WazeTypes.call(viewModel.invoke(currentFragment.get()),
                    WazeNames.get("ThemeViewModel.state"));
            Object header = WazeTypes.property(WazeTypes.call(state, WazeNames.get("StateFlow.value")),
                    "MarketplaceUiState.headerState");
            String title = header == null ? null : (String) WazeTypes.property(header, "CopilotHeaderState.title");
            if (title != null && !title.trim().isEmpty()) return title.trim();
        } catch (Throwable t) {
            Log.w(TAG, "Could not read the title of the page", t);
        }
        return "Waze theme";
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
