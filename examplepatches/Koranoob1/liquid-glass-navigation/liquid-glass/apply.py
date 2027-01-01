#!/usr/bin/env python3
"""Apply only to matching upstream source shapes; refuse partial or ambiguous changes."""
import argparse
from pathlib import Path

HERE = Path(__file__).resolve().parent
YT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/YouTubeGlassNavigationBar.java"
GLASS = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassCapsuleDrawable.java"
NAV = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java"
SETTINGS = "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/Settings.java"
FRAGMENT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/YouTubePreferenceFragment.java"
MENU = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/GlassMenusPatch.java"
OFFICIAL = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/liquidglass/LiquidGlassSettings.java"
PLAYER = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/GlassPlayerControlsPatch.java"
SPOOF = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/spoof/MicroGStreamSpoofingPatch.java"
SPOOF_PATCH = "patches/src/main/kotlin/app/morphe/patches/shared/misc/spoof/MicroGStreamSpoofingPatch.kt"
ARRAYS = "patches/src/main/resources/addresources/values/youtube/arrays.xml"
BUILD = "patches/build.gradle.kts"
EDITS = [
    # V12.50: the glass of the player buttons is our own (LiquidGlassPlayerButtons). The official class only hands over
    # where a background is made, and its own drawing is as it was. Its liquid glass still goes first, if it is on.
    # Since v2.9.0-dev.4 each place has a setting (Surface), so what is ours is decided there and ENABLED is as it was.
    (PLAYER, "            && isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()\n",
     "            && (isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get() || LiquidGlassPlayer.ENABLED)\n",
     "public static final boolean ENABLED"),
    (PLAYER, """        public boolean isGlass() {
""", """        public boolean isGlass() {
            if (isOurs()) return true;
""", "public enum Surface"),
    # A place that is off, or liquid glass, in the official settings is as chosen there.
    (PLAYER, """        /**
         * @return If the glass drawn here is liquid glass.
         */
""", """        /**
         * @return If the glass is drawn by {@link LiquidGlassPlayerButtons}.
         */
        boolean isOurs() {
            return this != HEATMAP && LiquidGlassPlayerButtons.isOn() && !(ENABLED && (!glass.get() || isLiquidGlass()));
        }

        /**
         * @return If the glass drawn here is liquid glass.
         */
""", "public enum Surface"),
    (PLAYER, "    public static Drawable toGlass(Drawable background) {\n", """    public static Drawable toGlass(Drawable background) {
        if (LiquidGlassPlayerButtons.isOn() && !LiquidGlassSettings.isPlayerButtonsActive()) return LiquidGlassPlayerButtons.toGlass(background);
""", "!public enum Surface"),
    (PLAYER, "    public static Drawable toGlass(Drawable background, Surface surface) {\n", """    public static Drawable toGlass(Drawable background, Surface surface) {
        if (surface.isOurs()) return LiquidGlassPlayerButtons.toGlass(background);
""", "public enum Surface"),
    (PLAYER, "    public static Drawable withoutGlass(Drawable background) {\n", """    public static Drawable withoutGlass(Drawable background) {
        if (LiquidGlassPlayerButtons.inGlass(background) != null) return LiquidGlassPlayerButtons.inGlass(background);
"""),
    (PLAYER, "    public static void onQuickActionsContainer(ViewGroup container) {\n        try {\n", """    public static void onQuickActionsContainer(ViewGroup container) {
        try {
            if (LiquidGlassPlayerButtons.isOn() && !LiquidGlassSettings.isPlayerButtonsActive()) {
                LiquidGlassPlayerButtons.onQuickActions(container);
                return;
            }
""", "!public enum Surface"),
    (PLAYER, "    public static void onQuickActionsContainer(ViewGroup container) {\n        try {\n", """    public static void onQuickActionsContainer(ViewGroup container) {
        try {
            if (Surface.QUICK_ACTIONS.isOurs()) {
                LiquidGlassPlayerButtons.onQuickActions(container);
                return;
            }
""", "public enum Surface"),
    # V12.57: the glass of the heatmap (v2.9.0-dev.2 and dev.3) follows the official setting only. ENABLED is also true for
    # our buttons, which would turn it on, with copies of the video of its own, for those who did not ask for it.
    (PLAYER, """    public static void onDrawHeatmap(View heatmap) {
        if (!ENABLED) {
""", """    public static void onDrawHeatmap(View heatmap) {
        if (!ENABLED || !Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()) {
""", "        if (ENABLED && drawnHeatmap != null) {"),
    # V12.35: finds how dark the app makes the video around the glass.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/CustomPlayerOverlayOpacityPatch.java", "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);",
     "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);\n        LiquidGlassPlayer.onScrim(scrimOverlay);"),
    # V12.43: glass behind the buttons at the top of the player.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/HidePlayerOverlayButtonsPatch.java", """                    pill.update(controlsLayout);
                }
""", """                    pill.update(controlsLayout);
                }
                LiquidGlassPlayer.styleTop(controlsLayout);
""", "!Surface.PLAYER_BUTTONS"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/HidePlayerOverlayButtonsPatch.java", """                    pill.update(controlsLayout);
                }
""", """                    pill.update(controlsLayout);
                }
                if (GlassPlayerControlsPatch.Surface.PLAYER_BUTTONS.isGlass()) LiquidGlassPlayer.styleTop(controlsLayout);
""", "Surface.PLAYER_BUTTONS"),
    # V12.38: when the miniplayer is closed, YouTube moves the bar out of the screen at once and then slides it in again.
    # Until 2.8.0-dev.6, which never lets it, the official patch only stopped that if the bar is not hidden by scrolling.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java", """    public static boolean disableAutoHidingNavigationBar() {
        return DISABLE_AUTO_HIDE_NAVIGATION_BAR;
""", """    public static boolean disableAutoHidingNavigationBar() {
        return true;
""", "disableAutoHidingNavigationBar"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/PlayerIcons.java", "    public static String shorts(String baseName, String appName) {\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }", "    public static String shorts(String baseName, String appName) {\n        // Shared by both the original constructor wrappers and the attribute-based\n        // wrappers introduced in Morphe v2.6.0-dev.8.\n        if (app.morphe.extension.youtube.patches.LiquidGlassButtons.isPatchIncluded()) {\n            String heart = null;\n            if (baseName.equals(\"morphe_shorts_like\")) heart = \"morphe_shorts_heart\";\n            else if (baseName.equals(\"morphe_shorts_like_fill\")) heart = \"morphe_shorts_heart_fill\";\n            if (heart != null) {\n                String candidate = shorts(SHORTS_STYLE, heart, heart);\n                if (exists(candidate)) return candidate;\n                if (exists(heart + \"_fluent\")) return heart + \"_fluent\";\n                if (exists(heart)) return heart;\n            }\n        }\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", """    public static void onShortsViewCreated(View view) {
""", """    public static void onShortsViewCreated(View view) {
        LiquidGlassShorts.onShortsViewCreated(view);
"""),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", """        private static void addLayout(ViewGroup overlay, View layout) {
""", """        private static void addLayout(ViewGroup overlay, View layout) {
            LiquidGlassShorts.onButtonsAdded(layout);
"""),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/dev/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/dev/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/main/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/main/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) return version;", "        if (hasFetchedPatchersVersion()) return version;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            latestPatchesVersion = version;", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            if (parseBundleVersion(version) == null) return null;\n            latestPatchesVersion = version;", '!static String parseVersion(JSONObject json)'),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) {\n            latestPatchesVersion = version;", "        if (parseBundleVersion(version) == null) return null;\n        if (version != null) {\n            latestPatchesVersion = version;", "static String parseVersion(JSONObject json)"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;", "    // Custom bundle versions are numeric x.y.z or x.y.z-dev.n; stable is newer\n    // than a prerelease with the same numeric core. Unknown versions are not updates.\n    @Nullable\n    private static int[] parseBundleVersion(String version) {\n        if (version == null) return null;\n        java.util.regex.Matcher matcher = java.util.regex.Pattern\n                .compile(\"^v?([0-9]+)\\\\.([0-9]+)\\\\.([0-9]+)(?:-dev\\\\.([0-9]+))?$\")\n                .matcher(version);\n        if (!matcher.matches()) return null;\n        try {\n            return new int[]{Integer.parseInt(matcher.group(1)),\n                    Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)),\n                    matcher.group(4) == null ? 1 : 0,\n                    matcher.group(4) == null ? 0 : Integer.parseInt(matcher.group(4))};\n        } catch (NumberFormatException ex) {\n            return null;\n        }\n    }\n\n    @Nullable\n    static Integer compareBundleVersions(String remote, String installed) {\n        int[] a = parseBundleVersion(remote);\n        int[] b = parseBundleVersion(installed);\n        if (a == null || b == null) return null;\n        for (int i = 0; i < a.length; i++) {\n            if (a[i] != b[i]) return Integer.compare(a[i], b[i]);\n        }\n        return 0;\n    }\n\n    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/MorpheAboutPreference.java", "        if (currentVersion != null) {\n            if (appPatchesVersion.equalsIgnoreCase(currentVersion)) {", "        Integer comparison = AboutRoutes.compareBundleVersions(currentVersion, appPatchesVersion);\n        if (comparison != null) {\n            if (comparison <= 0) {"),
    # V12.54: LiquidGlassMenuBackdrop draws the glass of the menus as their renderer, in place of the one of the
    # official "Liquid glass" patch. LiquidGlassMenuTint draws their color and rim.
    (MENU, "    static volatile BackdropRenderer backdropRenderer;", "    static volatile BackdropRenderer backdropRenderer = LiquidGlassMenuStyle.renderer();"),
    (MENU, "    public static void setBackdropRenderer(BackdropRenderer renderer) {\n", "    public static void setBackdropRenderer(BackdropRenderer renderer) {\n        if (LiquidGlassMenuStyle.isPatchIncluded()) return;\n"),
    (MENU, "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : cornerRadiusOf(originalBackground));", "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : LiquidGlassMenuTint.radius(cornerRadiusOf(originalBackground)));"),
    (MENU, "                final float radius = fillOutline.getRadius();", "                final float radius = LiquidGlassMenuTint.radius(fillOutline.getRadius());"),
    (MENU, "            if (drawnByRenderer) return;\n", "            if (LiquidGlassMenuTint.draw(canvas, this, fillPath, rimPath, fill.getAlpha())) return;\n            if (drawnByRenderer) return;\n"),
    (FRAGMENT, """    @Override
    protected void initialize() {""", """    // Runtime-only preference: no additional Android resource IDs or XML declarations.
    private void addLiquidGlassPreference() {
        if (!app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isPatchIncluded()) return;
        android.preference.Preference target = findPreference("morphe_navigation_bar_screen");
        if (!(target instanceof android.preference.PreferenceGroup group)
                || findPreference("morphe_liquid_glass_screen") != null) return;
        android.content.Context context = getActivity();
        if (context == null) return;
        boolean ko = "ko".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
        android.preference.Preference row = new android.preference.Preference(context);
        row.setKey("morphe_liquid_glass_screen");
        row.setPersistent(false);
        row.setTitle(ko ? "리퀴드 글래스" : "Liquid Glass");
        row.setSummary(ko ? "프리셋, 굴절, 투명도 및 절전 설정" : "Presets, refraction, tint and power saving");
        row.setOnPreferenceClickListener(p -> {
            LiquidGlassSettingsDialog.show(context, ko);
            return true;
        });
        group.addPreference(row);
    }

    @Override
    protected void initialize() {"""),
    (FRAGMENT, "            preferenceScreen = getPreferenceScreen();", """            preferenceScreen = getPreferenceScreen();
            addLiquidGlassPreference();""", '!            PreferenceScreen preferenceScreen = getPreferenceScreen();'),
    (FRAGMENT, "            PreferenceScreen preferenceScreen = getPreferenceScreen();\n", "            PreferenceScreen preferenceScreen = getPreferenceScreen();\n            addLiquidGlassPreference();\n", "            PreferenceScreen preferenceScreen = getPreferenceScreen();"),
    # The official "Liquid glass" patch (v2.8.0-dev.3) and ours draw the same bar. If both are
    # included, ours draws it and the official one keeps the miniplayer and the thumbnail badges.
    (OFFICIAL, "        return isPatchIncluded() && enabled && applyNavbar;", """        return isPatchIncluded() && enabled && applyNavbar
                && !(app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isPatchIncluded()
                && Settings.LIQUID_GLASS_ENABLED.get());""", "enabled && applyNavbar"),
    # Since v2.9.0-dev.2 it reads its settings directly.
    (OFFICIAL, "        return isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR);", """        return isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR)
                && !(app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isPatchIncluded()
                && Settings.LIQUID_GLASS_ENABLED.get());""", "!enabled && applyNavbar"),
    (SETTINGS, "    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY =", """    public enum LiquidGlassPreset { BALANCED, CLEAR, TINTED, CUSTOM }
    public static final BooleanSetting LIQUID_GLASS_HAPTIC = new BooleanSetting("morphe_liquid_glass_haptic", FALSE, true, parent(NAVIGATION_BAR_GLASS));
    public static final BooleanSetting LIQUID_GLASS_MINIMIZE = new BooleanSetting("morphe_liquid_glass_minimize", TRUE, true, parent(NAVIGATION_BAR_GLASS));
    public static final BooleanSetting LIQUID_GLASS_SHORTS_VIDEO = new BooleanSetting("morphe_liquid_glass_shorts_video", TRUE, true);
    public static final BooleanSetting LIQUID_GLASS_PLAYER_VIDEO = new BooleanSetting("morphe_liquid_glass_player_video", TRUE, true);
    public enum LiquidGlassQuality { ECONOMY, BALANCED, HIGH }
    public static final EnumSetting<LiquidGlassQuality> LIQUID_GLASS_QUALITY = new EnumSetting<>("morphe_liquid_glass_quality", LiquidGlassQuality.BALANCED, true, parent(NAVIGATION_BAR_GLASS));
    public static final BooleanSetting LIQUID_GLASS_ENABLED = new BooleanSetting("morphe_liquid_glass_enabled", TRUE, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability()));
    public static final EnumSetting<LiquidGlassPreset> LIQUID_GLASS_PRESET = new EnumSetting<>("morphe_liquid_glass_preset", LiquidGlassPreset.BALANCED, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED)));
    private static Setting.Availability liquidCustom() {
        return parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED),
                () -> LIQUID_GLASS_PRESET.get() == LiquidGlassPreset.CUSTOM);
    }
    public static final IntegerSetting LIQUID_GLASS_BLUR = new IntegerSetting("morphe_liquid_glass_blur", 28, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_REFRACTION = new IntegerSetting("morphe_liquid_glass_refraction", 65, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_OPACITY = new IntegerSetting("morphe_liquid_glass_opacity", 25, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_HIGHLIGHT = new IntegerSetting("morphe_liquid_glass_highlight", 40, true, liquidCustom());
    public static final BooleanSetting LIQUID_GLASS_POWER_SAVER = new BooleanSetting("morphe_liquid_glass_power_saver", TRUE, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED)));
    public static final BooleanSetting LIQUID_GLASS_TOUCH = new BooleanSetting("morphe_liquid_glass_touch", TRUE, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED)));
    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY ="""),
    (SETTINGS, "        SeekBarPreference.register(new SeekBarConfig(NAVIGATION_BAR_GLASS_OPACITY,", """        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_BLUR, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_REFRACTION, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_OPACITY, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_HIGHLIGHT, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(NAVIGATION_BAR_GLASS_OPACITY,"""),
    # V12.52: the glass navigation bar is our own: LiquidGlassBar draws it and LiquidGlassNavigationBar has its touches,
    # settings and hiding on scroll. The official classes lay the bar out and call ours in the places below.
    (GLASS, "    public static final class ButtonRipple extends RippleDrawable {", "    public static class ButtonRipple extends RippleDrawable {"),
    (YT, "return LiquidGlassNavBar.drawNavigationBar(drawable, this, canvas, capsule);",
     "return LiquidGlassNavBar.drawNavigationBar(drawable, this, canvas, capsule)\n"
     "                    || LiquidGlassNavigationBar.draw(drawable, canvas, capsule);"),
    (YT, "pivotBar.getViewTreeObserver().addOnPreDrawListener(() -> {",
     "LiquidGlassNavigationBar.addPreDrawListener(pivotBar, capsuleHost, glass, () -> {"),
    (YT, "                            && bar.getChildAt(0) instanceof ViewGroup tabs) {",
     "                            && bar.getChildAt(0) instanceof ViewGroup tabs && LiquidGlassNavigationBar.isMeasureDue(glass)) {"),
    (YT, "    private static void setButtonRipples(List<View> buttons, GlassCapsuleDrawable glass) {\n",
     "    private static void setButtonRipples(List<View> buttons, GlassCapsuleDrawable glass) {\n"
     "        if (LiquidGlassNavigationBar.setButtonRipples(buttons, glass, appButtonBackgrounds)) return;\n"),
    (YT, "    private static View getTabView(NavigationButton button) {", "    static View getTabView(NavigationButton button) {"),
    (YT, "    static void lightenBlurTint(Paint tint) {\n", "    static void lightenBlurTint(Paint tint) {\n"
     "        if (ENABLED && LiquidGlassNavigationBar.lightenBlurTint(tint, OPACITY_SCALE)) return;\n"),
    (YT, "return capsule.height() * CORNER_RADIUS_FRACTION;",
     "return capsule.height() * (LiquidGlassNavigationBar.isActive() ? 0.5f : CORNER_RADIUS_FRACTION);"),
    (NAV, "            if (Math.abs(listScrollDistance) < listScrollTouchSlop) return;",
     "            if (Math.abs(listScrollDistance) < LiquidGlassNavigationBar.scrollDistance(list, listScrollTouchSlop)) return;"),
    (NAV, "        ObjectAnimator animator = ObjectAnimator.ofFloat(container, View.TRANSLATION_Y,\n",
     """        ObjectAnimator liquidAnimator = LiquidGlassNavigationBar.shrinkAnimator(container, hide,
                NavigationBarPatch::drawNavigationBarBlurAgain, NavigationBarPatch::restorePageRoom);
        if (liquidAnimator != null) {
            navigationBarScrollAnimator = liquidAnimator;
            liquidAnimator.start();
            return;
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(container, View.TRANSLATION_Y,
"""),
    (NAV, "                container.setTranslationY(0);\n                container.setVisibility(View.VISIBLE);\n",
     "                container.setTranslationY(0);\n                LiquidGlassNavigationBar.resetHidden();\n"
     "                container.setVisibility(View.VISIBLE);\n"),
    (NAV, "    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {\n",
     """    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {
        MotionEvent liquidEvent = LiquidGlassNavigationBar.onTouch(event, tabLongPressed);
        if (liquidEvent != event) {
            cancelTabLongPress();
            touchedTabRef = new WeakReference<>(null);
            tabLongPressed = false;
            return liquidEvent;
        }
"""),
    # V12.67: the token API of Morphe is a private service that only the official patches may use, and an app that uses it
    # has to state that it was not patched with a fork. That is not true for this bundle, so the API and the statement are
    # taken out. YouTube makes its tokens on the device as before. If an anchor here is not found, look at what changed. Never build with the API in it.
    (SPOOF, """        LOCAL("app.morphe.microg.local", "Local token"),
        /**
         * Made by Morphe.
         */
        API("app.morphe.microg.api", "API token");
""", """        LOCAL("app.morphe.microg.local", "Local token");
"""),
    (SPOOF, "            return IS_YOUTUBE_MUSIC ? API : LOCAL;\n", "            return IS_YOUTUBE_MUSIC ? DISABLED : LOCAL;\n"),
    (SPOOF, """    private static final String API_STATEMENT_KEY = "app.morphe.microg.api.statement";
    /**
     * Forks and derivative works must change this statement, because it is not true for them.
     * <p>
     * The terms of the NOTICE file (GPLv3 Section 7c) prohibit misrepresenting the origin of this code,
     * and require that modified versions are marked as different from the original. A fork or derivative work
     * that keeps this text claims to be the official Morphe patches, which these terms do not allow.
     * <p>
     * The Morphe token API is not part of this code and has no open source license. It is a private service that
     * only the official Morphe patches may use. Forks and derivative works must use local spoofing or
     * 'Spoof video streams' instead.
     */
    private static final String API_STATEMENT = "This app was patched with the official patches of "
            + "https://github.com/MorpheApp/morphe-patches, and not with a fork or derivative work. "
            + "I understand that the Morphe token API is a private service, is not open source, "
            + "and must not be used by any other project.";
""", """    // This bundle is a derivative work, so it has no token API and no statement for it.
"""),
    (SPOOF, """    /**
     * Injection point.
     * Called each time the app connects to a service of Google Play services.
     *
     * @param serviceAction Original action of the service.
     * @param extras        What the app sends to the service.
     */
    public static void addApiStatement(@Nullable String serviceAction, Bundle extras) {
        try {
            if (isApiUsed(serviceAction)) {
                extras.putString(API_STATEMENT_KEY, API_STATEMENT);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "addApiStatement failure", ex);
        }
    }

    static boolean isApiUsed(@Nullable String serviceAction) {
        return MicroGStreamSpoofing.API.serviceAction.equals(getOverriddenServiceAction(serviceAction));
    }

    /**
     * Injection point.
     * The app does not wait long enough for its first token.
""", """    /**
     * Injection point.
     * The app does not wait long enough for its first token. This bundle only has the ones of the device.
"""),
    (SPOOF_PATCH, """        // Morphe MicroG only gives out tokens of the API to apps that send a statement.
        GetRemoteServiceFingerprint.let {
            it.method.apply {
                val extrasIndex = it.instructionMatches[1].index
                val extrasRegister = getInstruction<OneRegisterInstruction>(extrasIndex).registerA
                val clientRegister = it.instructionMatches.first().instruction.registersUsed.first()
                val actionRegister = getFreeRegisterProvider(
                    extrasIndex + 1, 1, extrasRegister, clientRegister
                ).getFreeRegister()
                val getServiceAction = PoTokenServiceActionFingerprint.method.name

                addInstructions(
                    extrasIndex + 1,
                    \"\"\"
                        invoke-virtual { v$clientRegister }, $definingClass->$getServiceAction()Ljava/lang/String;
                        move-result-object v$actionRegister
                        invoke-static { v$actionRegister, v$extrasRegister }, $EXTENSION_CLASS->addApiStatement(Ljava/lang/String;Landroid/os/Bundle;)V
                    \"\"\"
                )
            }
        }
""", """        // This bundle has no token API, so nothing is sent with the request.
"""),
    (ARRAYS, """        <item>@string/morphe_microg_stream_spoofing_entry_2</item>
        <item>@string/morphe_microg_stream_spoofing_entry_3</item>
    </string-array>
    <string-array name="morphe_microg_stream_spoofing_entry_values">
        <item>DISABLED</item>
        <item>LOCAL</item>
        <item>API</item>
""", """        <item>@string/morphe_microg_stream_spoofing_entry_2</item>
    </string-array>
    <string-array name="morphe_microg_stream_spoofing_entry_values">
        <item>DISABLED</item>
        <item>LOCAL</item>
"""),
    # V12.68: this bundle is for YouTube only, as the user asked. The patches of YouTube Music and Reddit stay in the source,
    # so its archive is complete, but are not compiled or put into the bundle. The patches of YouTube do not use them.
    (BUILD, """    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
""", """    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
    sourceSets["main"].kotlin.exclude("app/morphe/patches/music/**", "app/morphe/patches/reddit/**")
}
"""),
    (BUILD, """        exclude("addresources/values-*/*/strings.xml")
""", """        exclude("addresources/values-*/*/strings.xml")
        listOf("music", "reddit").forEach { app ->
            exclude("addresources/values*/$app/**", "addresources-json/*/$app.json", "settings/$app/**", "extensions/$app.mpe")
        }
"""),
]
ADDITIONS = {
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassBar.java": "LiquidGlassBar.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassNavigationBar.java": "LiquidGlassNavigationBar.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassPlayer.java": "LiquidGlassPlayer.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassPlayerButtons.java": "LiquidGlassPlayerButtons.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassVideo.java": "LiquidGlassVideo.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/overlay/LiquidGlassPlayerPatch.kt": "LiquidGlassPlayerPatch.kt",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassButtons.java": "LiquidGlassButtons.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassShorts.java": "LiquidGlassShorts.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassShortsPress.java": "LiquidGlassShortsPress.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/LiquidGlassButtonsPatch.kt": "LiquidGlassButtonsPatch.kt",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuStyle.java": "LiquidGlassMenuStyle.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuBackdrop.java": "LiquidGlassMenuBackdrop.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuTint.java": "LiquidGlassMenuTint.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/glassmenus/LiquidGlassMenusPatch.kt": "LiquidGlassMenusPatch.kt",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassMotion.java": "LiquidGlassMotion.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassTabClip.java": "LiquidGlassTabClip.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/LiquidGlassSettingsDialog.java": "LiquidGlassSettingsDialog.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/LiquidGlassBarPreview.java": "LiquidGlassBarPreview.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassRenderer.java": "LiquidGlassRenderer.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/LiquidGlassNavigationPatch.kt": "LiquidGlassNavigationPatch.kt",
}

def apply(root):
    pending = {}
    for rel, before, after, *when in EDITS:
        path = root / rel
        # "?": a file that only newer upstream versions have.
        if when and when[0] == "?":
            if not path.exists():
                continue
            when = []
        original = pending.get(path, path.read_text(encoding="utf-8"))
        # Optional upstream-shape condition: "marker" must be present, "!marker" absent.
        if when and (when[0][1:] in original if when[0].startswith("!") else when[0] not in original):
            continue
        if original.count(after) == 1:
            continue
        if original.count(before) != 1:
            raise ValueError(f"Unsupported upstream anchor: {rel}: {before!r}")
        pending[path] = original.replace(before, after, 1)
    for rel, source in ADDITIONS.items():
        path = root / rel
        expected = (HERE / source).read_text(encoding="utf-8")
        if not path.parent.is_dir():
            raise ValueError(f"Missing upstream directory: {rel}")
        if path.exists() and path.read_text(encoding="utf-8") != expected:
            raise ValueError(f"Existing file differs: {rel}")
        pending[path] = expected
    for path, value in pending.items():
        path.write_text(value, encoding="utf-8")
    print("Liquid Glass overlay applied or already present.")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("root", type=Path)
    apply(parser.parse_args().root.resolve())
