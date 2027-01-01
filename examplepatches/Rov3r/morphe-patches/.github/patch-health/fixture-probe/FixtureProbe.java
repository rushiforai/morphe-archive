package com.rov3r.patchhealth.video.consumption;

import android.app.Activity;
import android.app.Dialog;
import android.app.Instrumentation;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.XmlResourceParser;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/** Test-only code. The extension is loaded from the installed target, never bundled here. */
@SuppressWarnings("deprecation")
public final class FixtureProbe extends Instrumentation {
    private static final String PREFIX = "com.rov3r.extension.vsco.";
    private static final String[] KEYS = {
        "download_tools", "copy_link_button", "share_link_button", "profile_photo_viewer",
        "hide_action_favorite", "hide_action_repost", "hide_action_message",
        "hide_profile_follow", "hide_profile_message", "hide_member_badge",
        "hide_suggested_users", "hide_membership_promotions", "hide_promotional_cards",
        "force_full_resolution", "disable_video_autoplay", "always_unmute_video", "block_usage_analytics",
        "block_marketing_attribution"
    };

    private Context context;
    private SharedPreferences prefs;
    private Class<?> settings;
    private Class<?> downloads;
    private boolean subset;
    private boolean synthetic;
    private boolean ready;

    @Override
    public void onCreate(Bundle args) {
        super.onCreate(args);
        subset = args != null && "true".equals(args.getString("subset"));
        synthetic = args != null && "true".equals(args.getString("synthetic"));
        start();
    }

    @Override
    public void onStart() {
        Bundle result = new Bundle();
        runOnMainSync(() -> {
            context = new ContextThemeWrapper(getTargetContext(), android.R.style.Theme_Material_Light_NoActionBar);
            prefs = context.getSharedPreferences("rov3r_morphe_vsco", Context.MODE_PRIVATE);
            try {
                settings = load("PatchSettings");
                downloads = load("DownloadPostsPatch");
                ready = true;
            } catch (ClassNotFoundException error) {
                ready = false;
            }
            if (subset) {
                probe(result, "selection_isolation", this::selection);
                return;
            }
            probe(result, "host_layouts", this::layouts);
            for (String key : KEYS) {
                probe(result, key, () -> {
                    expect(available(key));
                    checkFeature(key);
                });
            }
        });
        finish(Activity.RESULT_OK, result);
    }

    private interface Check {
        void run() throws Exception;
    }

    private static final class Unavailable extends Exception {}

    private void probe(Bundle result, String key, Check check) {
        if (!ready || !prefs.edit().clear().commit()) {
            result.putString(key, "blocked");
            return;
        }
        try {
            check.run();
            result.putString(key, "passed");
        } catch (Unavailable error) {
            result.putString(key, "blocked");
        } catch (AssertionError | ReflectiveOperationException error) {
            result.putString(key, "failed");
        } catch (Exception error) {
            result.putString(key, "blocked");
        } finally {
            prefs.edit().clear().commit();
        }
    }

    private static void expect(boolean condition) {
        if (!condition) throw new AssertionError();
    }

    private Class<?> load(String name) throws ClassNotFoundException {
        return Class.forName(PREFIX + name, true, getTargetContext().getClassLoader());
    }

    private static Object call(Class<?> type, String name, Class<?>[] signature, Object... args)
        throws ReflectiveOperationException {
        Method method = type.getDeclaredMethod(name, signature);
        method.setAccessible(true);
        return method.invoke(null, args);
    }

    private boolean available(String key) throws Exception {
        return (Boolean) call(settings, "available", new Class<?>[] {Context.class, String.class}, context, key);
    }

    private boolean enabled(String key) throws Exception {
        return (Boolean) call(settings, "enabled", new Class<?>[] {Context.class, String.class, boolean.class},
            context, key, false);
    }

    private void toggle(String key, boolean value) {
        expect(prefs.edit().putBoolean(key, value).commit());
    }

    private int id(String type, String name) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    private ImageButton button(String name) {
        int resource = id("id", name);
        expect(resource != 0);
        ImageButton button = new ImageButton(context);
        button.setId(resource);
        return button;
    }

    private LinearLayout detailRow() {
        LinearLayout row = new LinearLayout(context);
        for (String name : new String[] {"detail_view_favorite_button", "detail_view_forward_button"}) {
            row.addView(button(name), new LinearLayout.LayoutParams(48, 48));
        }
        return row;
    }

    private void beforeDraw(View root) throws Exception {
        call(settings, "applyBeforeDraw", new Class<?>[] {Context.class, View.class}, context, root);
    }

    private void attachDetail(View root) throws Exception {
        call(downloads, "attachDownloadButton", new Class<?>[] {View.class}, root);
    }

    private void attachFeed(View root) throws Exception {
        call(downloads, "attachFeedButtons", new Class<?>[] {View.class}, root);
    }

    private void checkFeature(String key) throws Exception {
        switch (key) {
            case "download_tools": download(); break;
            case "copy_link_button": link(true); break;
            case "share_link_button": link(false); break;
            case "profile_photo_viewer": profile(); break;
            case "hide_action_favorite": visibility(key, "detail_view_favorite_button"); break;
            case "hide_action_repost": visibility(key, "detail_view_republish_button"); break;
            case "hide_action_message": visibility(key, "detail_view_forward_button"); break;
            case "hide_profile_follow": visibility(key, "user_profile_follow_button"); break;
            case "hide_profile_message": visibility(key, "user_profile_message_button", "message_bullet_divider"); break;
            case "hide_member_badge": visibility(key, "membership_badge", "member_badge"); break;
            case "hide_suggested_users": visibility(key, "suggested_users", "suggested_users_bookstack_view",
                "suggested_users_carousel", "suggested_users_carousel_indicator", "suggested_users_text_holder",
                "suggestions_from_follow_caption", "suggestions_from_follow_item", "suggestions_from_follow_list",
                "suggestions_from_follow_title"); break;
            case "hide_membership_promotions": visibility(key, "upgrade", "member_hub", "global_menu_vsco_one_card",
                "btn_start_membership", "carousel_and_banner", "subscription_message", "upsell_banner_cta_button",
                "upsell_banner_text"); break;
            case "hide_promotional_cards": visibility(key, "edit_upsell_banner", "import_view_video_upsell_cta",
                "preset_promo_button", "preset_promo_description", "preset_promo_image_slider",
                "recipes_manager_upsell_layout", "studio_upsell_background", "upsell_description", "upsell_icon",
                "upsell_title"); break;
            case "force_full_resolution": fullResolution(); break;
            case "disable_video_autoplay": autoplay(); break;
            case "always_unmute_video": unmute(); break;
            case "block_usage_analytics": analytics("firebase_key"); break;
            case "block_marketing_attribution": analytics("appsflyer_key"); break;
            default: throw new AssertionError();
        }
    }

    /** Inspect the real compiled XML via resource IDs, not decoded proprietary files. */
    private int countLayoutId(String layout, String entry, String className) throws Exception {
        int layoutId = id("layout", layout);
        if (layoutId == 0) throw new Unavailable();
        int entryId = id("id", entry);
        if (entryId == 0) return 0;
        int count = 0;
        try (XmlResourceParser xml = context.getResources().getLayout(layoutId)) {
            for (int event = xml.getEventType(); event != XmlResourceParser.END_DOCUMENT; event = xml.next()) {
                if (event == XmlResourceParser.START_TAG && xml.getAttributeResourceValue(
                    "http://schemas.android.com/apk/res/android", "id", 0) == entryId) {
                    if (className != null) expect(className.equals(xml.getName()));
                    count++;
                }
            }
        }
        return count;
    }

    private void layouts() throws Exception {
        expect(countLayoutId("global_menu", "morphe_patch_settings", null) == 1);
        downloadLayouts(1);
    }

    private void downloadLayouts(int expected) throws Exception {
        String view = PREFIX + "MorpheDownloadButton";
        expect(countLayoutId("image_model_item_with_interactions", "morphe_vsco_feed_image_download_button", view) == expected);
        expect(countLayoutId("video_model_item_with_interactions", "morphe_vsco_feed_video_download_button", view) == expected);
        expect(countLayoutId("media_detail_view", "morphe_vsco_detail_download_button", view) == expected);
        expect(countLayoutId("video_detail_view", "morphe_vsco_detail_download_button", view) == expected);
    }

    private void download() throws Exception {
        LinearLayout row = detailRow();
        attachDetail(row);
        attachDetail(row);
        View download = row.findViewWithTag("rov3r_morphe_vsco_download_button");
        expect(download != null && download.hasOnClickListeners());
        int children = row.getChildCount();
        attachDetail(row);
        expect(row.getChildCount() == children);
        toggle("download_tools", false);
        beforeDraw(row);
        expect(download.getVisibility() == View.GONE);
        toggle("download_tools", true);
        beforeDraw(row);
        expect(download.getVisibility() == View.VISIBLE);

        for (String anchor : new String[] {"image_item_favorite_button", "video_item_favorite_button"}) {
            RelativeLayout feed = new RelativeLayout(context);
            feed.addView(button(anchor), new RelativeLayout.LayoutParams(48, 48));
            attachFeed(feed);
            attachFeed(feed);
            expect(feed.getChildCount() == 2 && feed.findViewWithTag("rov3r_morphe_vsco_feed_download_button") != null);
        }
        toggle("include_timestamp", false);
        String name = (String) call(downloads, "createFileName",
            new Class<?>[] {Context.class, String.class, String.class, String.class, String.class},
            context, "42", "sample", "image", ".jpg");
        expect("vsco_42.jpg".equals(name));
        expect((Boolean) call(load("HlsDownloader"), "isHls", new Class<?>[] {String.class},
            "https://example.invalid/a.m3u8"));
    }

    private void overflow(LinearLayout menu, boolean copy) throws Exception {
        call(downloads, "addOverflowAction", new Class<?>[] {LinearLayout.class, Dialog.class,
            String.class, String.class, boolean.class}, menu, null,
            copy ? "probe-copy" : "probe-share", "Probe", copy);
    }

    private void link(boolean copy) throws Exception {
        String key = copy ? "copy_link_button" : "share_link_button";
        String tag = copy ? "rov3r_morphe_vsco_copy_button" : "rov3r_morphe_vsco_share_button";
        LinearLayout menu = new LinearLayout(context);
        overflow(menu, copy);
        overflow(menu, copy);
        expect(menu.getChildCount() == 1 && menu.getChildAt(0).hasOnClickListeners());
        LinearLayout row = detailRow();
        toggle("hide_action_favorite", true);
        toggle("copy_link_button", copy);
        toggle("share_link_button", !copy);
        attachDetail(row);
        beforeDraw(row);
        View shortcut = row.findViewWithTag(tag);
        expect(shortcut != null && shortcut.hasOnClickListeners() && shortcut.getVisibility() == View.VISIBLE);
        toggle(key, false);
        beforeDraw(row);
        expect(shortcut.getVisibility() == View.GONE);
    }

    /** Capture the installed handler without invoking Android's detached-view fallback. */
    private static final class ProfileImage extends ImageButton {
        View.OnLongClickListener listener;
        ProfileImage(Context context) { super(context); }
        @Override public void setOnLongClickListener(View.OnLongClickListener value) {
            super.setOnLongClickListener(value);
            listener = value;
        }
    }

    private void profile() throws Exception {
        ProfileImage photo = new ProfileImage(context);
        Class<?> viewer = load("ProfilePhotoPatch");
        Class<?>[] bind = {View.class, String.class, String.class};
        call(viewer, "attachViewer", bind, photo,
            "https://example.invalid/profile.jpg", "synthetic");
        expect(photo.isLongClickable() && photo.listener != null);
        toggle("profile_photo_viewer", false);
        // Disabled must refuse the gesture; never invoke the enabled network path.
        expect(!photo.listener.onLongClick(photo));
        Class<?>[] string = {String.class};
        String url = "https://example.invalid/profile.jpg";
        expect(url.equals(call(viewer, "stripSizeQuery", string, url + "?w=96x&c=1")));
        expect((url + "?sig=a%2Fb").equals(call(viewer, "stripSizeQuery", string, url + "?sig=a%2Fb")));
        expect((url + "?w=96x&c=1&sig=x").equals(
            call(viewer, "stripSizeQuery", string, url + "?w=96x&c=1&sig=x")));
        expect(".jpg".equals(call(viewer, "imageExtension", string, "image/jpeg")));
        expect(".png".equals(call(viewer, "imageExtension", string, "image/png")));
        expect(".webp".equals(call(viewer, "imageExtension", string, "image/webp")));
        expect(call(viewer, "imageExtension", string, "text/html") == null);
        toggle("profile_photo_viewer", true);
        call(viewer, "attachViewer", bind, photo, "https://", "synthetic");
        expect(!photo.listener.onLongClick(photo)); // invalid/recycled binding cannot open old photo

        if (!synthetic) {
            // Validate the exact native file-request interface on the installed 508 fixture.
            ClassLoader loader = getTargetContext().getClassLoader();
            Class<?> glide = Class.forName("com.vsco.cam.utility.imagecache.glide.GlideUtil", false, loader);
            Class<?> manager = Class.forName("com.bumptech.glide.RequestManager", false, loader);
            Class<?> request = Class.forName("com.bumptech.glide.DrawableTypeRequest", false, loader);
            Class<?> future = Class.forName("com.bumptech.glide.request.RequestFutureTarget", false, loader);
            expect(glide.getMethod("c", Context.class, boolean.class).getReturnType() == manager);
            expect(manager.getMethod("i", String.class).getReturnType() == request);
            expect(request.getMethod("r", int.class, int.class).getReturnType().isAssignableFrom(future));
            expect(java.util.concurrent.Future.class.isAssignableFrom(future));
            expect(Runnable.class.isAssignableFrom(future));
            profileCacheHit(loader);
        }
    }

    /** Seed only a disposable synthetic image in the installed app's actual Glide cache. */
    private void profileCacheHit(ClassLoader loader) throws Exception {
        Class<?> glide = Class.forName("com.bumptech.glide.Glide", false, loader);
        Object instance = glide.getMethod("c", Context.class).invoke(null, context.getApplicationContext());
        Object engine = readNativeField(instance, "b");
        Object provider = readNativeField(engine, "g");
        Method getDisk = provider.getClass().getDeclaredMethod("a");
        getDisk.setAccessible(true);
        Object disk = getDisk.invoke(provider);
        Class<?> key = Class.forName("com.bumptech.glide.load.Key", false, loader);
        Class<?> signature = Class.forName("com.bumptech.glide.signature.EmptySignature", false, loader);
        java.lang.reflect.Field empty = signature.getDeclaredField("a");
        empty.setAccessible(true);
        Class<?> original = Class.forName("com.bumptech.glide.load.engine.OriginalKey", false, loader);
        java.lang.reflect.Constructor<?> constructor = original.getDeclaredConstructor(String.class, key);
        constructor.setAccessible(true);
        String url = "https://example.invalid/" + java.util.UUID.randomUUID() + ".png";
        Object cacheKey = constructor.newInstance(url, empty.get(null));
        Class<?> diskCache = Class.forName("com.bumptech.glide.load.engine.cache.DiskCache", false, loader);
        Class<?> writer = Class.forName("com.bumptech.glide.load.engine.cache.DiskCache$Writer", false, loader);
        android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(
            2, 2, android.graphics.Bitmap.Config.ARGB_8888);
        byte[] png;
        try {
            java.io.ByteArrayOutputStream data = new java.io.ByteArrayOutputStream();
            expect(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, data));
            png = data.toByteArray();
        } finally {
            bitmap.recycle();
        }
        Object proxy = java.lang.reflect.Proxy.newProxyInstance(loader, new Class<?>[] {writer},
            (ignored, method, args) -> {
                if (!"a".equals(method.getName())) throw new UnsupportedOperationException();
                try (java.io.FileOutputStream stream = new java.io.FileOutputStream((java.io.File) args[0])) {
                    stream.write(png);
                    return true;
                }
            });
        Class<?> cache = load("NativePhotoCache");
        try {
            diskCache.getMethod("a", key, writer).invoke(disk, cacheKey, proxy);
            // Assert the source exists before invoking the viewer path, so this
            // test cannot accidentally make a real network request.
            Object file = diskCache.getMethod("b", key).invoke(disk, cacheKey);
            expect(file instanceof java.io.File);
            Class<?>[] lookup = {Context.class, String.class};
            expect(file.equals(call(cache, "sourceFile", lookup, context, url)));
            expect(file.equals(call(cache, "requestProfileSource", lookup, context, url)));
            Class<?>[] open = {Context.class, String.class, String.class};
            try (java.io.InputStream input = (java.io.InputStream) call(cache, "open", open,
                    context, url, "image/png")) {
                expect(input != null);
                java.io.ByteArrayOutputStream copied = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                for (int count; (count = input.read(buffer)) != -1;) copied.write(buffer, 0, count);
                expect(java.util.Arrays.equals(png, copied.toByteArray()));
            }
            expect(call(cache, "open", open, context, url, "image/jpeg") == null);
        } finally {
            diskCache.getMethod("c", key).invoke(disk, cacheKey);
        }
    }

    private static Object readNativeField(Object target, String name) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private void visibility(String key, String... aliases) throws Exception {
        boolean found = false;
        for (String alias : aliases) {
            int resource = id("id", alias);
            if (resource == 0) continue;
            found = true;
            View view = new View(context);
            view.setId(resource);
            view.setVisibility(View.INVISIBLE);
            toggle(key, false);
            beforeDraw(view);
            expect(view.getVisibility() == View.INVISIBLE);
            toggle(key, true);
            beforeDraw(view);
            expect(view.getVisibility() == View.GONE);
            toggle(key, false);
            beforeDraw(view);
            expect(view.getVisibility() == View.INVISIBLE);
        }
        // Missing all known resource IDs is a version-specific compatibility failure.
        expect(found);
    }

    private void autoplay() throws Exception {
        SharedPreferences nativePrefs = PreferenceManager.getDefaultSharedPreferences(context);
        String key = "key_video_autoplay_enabled_state";
        boolean hadValue = nativePrefs.contains(key);
        String original = nativePrefs.getString(key, null);
        try {
            expect(nativePrefs.edit().putString(key, "WIFI_ONLY").commit());
            Class<?>[] signature = {Context.class, boolean.class};
            call(settings, "applyAutoplayPreference", signature, context, true);
            expect("NEVER".equals(nativePrefs.getString(key, "")));
            call(settings, "applyAutoplayPreference", signature, context, false);
            expect("WIFI_ONLY".equals(nativePrefs.getString(key, "")));
        } finally {
            SharedPreferences.Editor editor = nativePrefs.edit();
            if (hadValue) editor.putString(key, original); else editor.remove(key);
            editor.commit();
        }
    }

    /** Known adapter shape with no real player or network request. */
    public static final class Player {
        float volume;
        public void setVolume(float value) { volume = value; }
    }

    public static final class ProbeVideoView extends View {
        final Player player = new Player();
        ProbeVideoView(Context context) { super(context); }
        public Player getPlayer() { return player; }
    }

    private void unmute() throws Exception {
        ProbeVideoView video = new ProbeVideoView(context);
        toggle("always_unmute_video", false);
        beforeDraw(video);
        expect(video.player.volume == 0f);
        toggle("always_unmute_video", true);
        beforeDraw(video);
        expect(video.player.volume == 1f);
    }

    /** Test removal/restoration against synthetic integrations, not a live SDK registry. */
    private void analytics(String key) throws Exception {
        Map<String, Object> integrations = new HashMap<>();
        Object selected = new Object();
        Object other = new Object();
        integrations.put(key, selected);
        integrations.put("unrelated", other);
        Class<?>[] signature = {Map.class, boolean.class, String[].class};
        call(settings, "toggleIntegrations", signature, integrations, true, new String[] {key});
        expect(!integrations.containsKey(key) && integrations.get("unrelated") == other);
        call(settings, "toggleIntegrations", signature, integrations, false, new String[] {key});
        expect(integrations.get(key) == selected && integrations.get("unrelated") == other);
    }

    /** Exercise the actual injected URL selector without contacting a media server. */
    public static final class PhotoModel {
        private final boolean dsco;

        PhotoModel(boolean dsco) {
            this.dsco = dsco;
        }

        public boolean isDsco() { return dsco; }
        public String getResponsiveImageUrl() { return "//example.invalid/photo.jpg"; }
    }

    private void fullResolution() throws Exception {
        Class<?> cache = load("NativePhotoCache");
        Class<?>[] signature = {View.class, String.class, Object.class};
        View view = new View(context);
        String preview = "https://example.invalid/photo.jpg?w=320";
        String original = "https://example.invalid/photo.jpg";
        PhotoModel photo = new PhotoModel(false);
        toggle("force_full_resolution", false);
        expect(preview.equals(call(cache, "selectDetailUrl", signature, view, preview, photo)));
        toggle("force_full_resolution", true);
        expect(original.equals(call(cache, "selectDetailUrl", signature, view, preview, photo)));
        expect(preview.equals(call(cache, "selectDetailUrl", signature, view, preview, new PhotoModel(true))));
        // Search/non-home feed models must not be resized by the shared adapter hook.
        expect(preview.equals(call(cache, "selectFeedUrl", signature, view, preview, photo)));
        // An unattached/recycled view is not an authorized cache lookup candidate.
        expect(call(cache, "boundUrl", new Class<?>[] {Context.class, Object.class, String.class},
            context, photo, original) == null);
    }

    private void selection() throws Exception {
        for (String key : KEYS) {
            boolean selected = "copy_link_button".equals(key) || (synthetic && "hide_action_favorite".equals(key));
            expect(available(key) == selected);
            toggle(key, true);
            expect(enabled(key) == selected);
        }
        LinearLayout row = detailRow();
        attachDetail(row);
        attachDetail(row);
        expect(row.getChildCount() == 3);
        expect(row.findViewWithTag("rov3r_morphe_vsco_copy_button") != null);
        expect(row.findViewWithTag("rov3r_morphe_vsco_download_button") == null);
        expect(row.findViewWithTag("rov3r_morphe_vsco_share_button") == null);
        LinearLayout menu = new LinearLayout(context);
        overflow(menu, true);
        overflow(menu, false);
        expect(menu.getChildCount() == 1);
        expect(countLayoutId("global_menu", "morphe_patch_settings", null) == 1);
        downloadLayouts(0);
    }
}
