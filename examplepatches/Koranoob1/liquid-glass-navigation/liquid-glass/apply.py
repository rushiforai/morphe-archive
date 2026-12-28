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
BACKDROP = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/AppBackdropDrawable.java"
OFFICIAL = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/liquidglass/LiquidGlassSettings.java"
PLAYER = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/GlassPlayerControlsPatch.java"
EDITS = [
    # V12.33: the official glass of the player buttons draws its copy of the video through our lens.
    # Official 2.7 and 2.8 differ where a condition is given.
    (PLAYER, """            && isPatchIncluded()
            && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()
""", """            && (isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get() || LiquidGlassPlayer.ENABLED)
""", "!LiquidGlassSettings"),
    (PLAYER, "            && isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()\n",
     "            && (isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get() || LiquidGlassPlayer.ENABLED)\n", "LiquidGlassSettings"),
    (PLAYER, "            return enabled && ", "            return !LiquidGlassPlayer.ENABLED && enabled && "),
    (PLAYER, """        final Bitmap videoCopy(View video) {
""", """        final Bitmap videoCopy(View video) {
            if (LiquidGlassPlayer.isPaused(video)) {
                drawnWithCopy = false;
                return null;
            }
""", "!LiquidGlassSettings"),
    (PLAYER, """        final Bitmap videoCopy(View video) {
""", """        final Bitmap videoCopy(View video) {
            if (!isLiquidGlassDrawnWithCopy() && LiquidGlassPlayer.isPaused(video)) {
                drawnWithCopy = false;
                return null;
            }
            // V12.45: also before the first picture, as the video is not copied until the button is seen.
            if (LiquidGlassPlayer.ENABLED && getCallback() instanceof View host) {
                watch(host);
            }
""", "LiquidGlassSettings"),
    (PLAYER, """        boolean draw(Canvas canvas, Bitmap copy, RectF video, RectF shape, Path clip, int alpha, float density) {
""", """        boolean draw(Canvas canvas, Bitmap copy, RectF video, RectF shape, Path clip, int alpha, float density) {
            if (LiquidGlassPlayer.ENABLED) {
                return LiquidGlassPlayer.draw(canvas, copy, video, shape, clip, alpha, density);
            }
""", "!LiquidGlassSettings"),
    (PLAYER, """        void draw(Canvas canvas, Bitmap copy, RectF video, RectF shape, Path clip, int alpha, float density) {
""", """        void draw(Canvas canvas, Bitmap copy, RectF video, RectF shape, Path clip, int alpha, float density) {
            if (LiquidGlassPlayer.ENABLED) {
                LiquidGlassPlayer.draw(canvas, copy, video, shape, clip, alpha, density);
                return;
            }
""", "LiquidGlassSettings"),
    # V12.37: the picture of the video changes together with the video, and the glass lights up where it is touched.
    # The official liquid glass of 2.8 keeps its own copy, as does the video in the feed.
    (PLAYER, "        static void keepCopying(WatchedGlass glass, View video) {\n", """        static void keepCopying(WatchedGlass glass, View video) {
            if (LiquidGlassPlayer.ENABLED) {
                LiquidGlassVideo.picture(glass, video);
                return;
            }
""", "!LiquidGlassSettings"),
    (PLAYER, "                    VideoCopy.PLAYER.keepCopying(this, video);\n", """                    if (LiquidGlassPlayer.ENABLED && !isLiquidGlassDrawnWithCopy()) {
                        LiquidGlassVideo.picture(this, video);
                    } else {
                        VideoCopy.PLAYER.keepCopying(this, video);
                    }
""", "LiquidGlassSettings"),
    (PLAYER, "            keepCopying(glass, video);\n            return shown;", """            if (LiquidGlassPlayer.ENABLED) {
                // V12.45: also before the first picture, as the video is not copied until the button is seen.
                if (glass.getCallback() instanceof View host) {
                    glass.watch(host);
                }
                return LiquidGlassVideo.picture(glass, video);
            }
            keepCopying(glass, video);
            return shown;""", "!LiquidGlassSettings"),
    (PLAYER, "            return VideoCopy.PLAYER.get(this, video);\n", """            return LiquidGlassPlayer.ENABLED && !isLiquidGlassDrawnWithCopy()
                    ? LiquidGlassVideo.picture(this, video) : VideoCopy.PLAYER.get(this, video);
""", "LiquidGlassSettings"),
    (PLAYER, "        abstract boolean hasChanged(View host);\n", """        abstract boolean hasChanged(View host);

        @Override
        public void setHotspot(float x, float y) {
            super.setHotspot(x, y);
            LiquidGlassPlayer.onTouch(getCallback(), x, y);
        }
"""),
    # Official 2.8 already follows a zoomed video.
    (PLAYER, "        final void getVideoRect(View host, View video, RectF rect) {\n", """        final void getVideoRect(View host, View video, RectF rect) {
            if (LiquidGlassPlayer.ENABLED) {
                LiquidGlassPlayer.updateVideoRect(host, video, rect);
                return;
            }
""", "!LiquidGlassSettings"),
    (PLAYER, "        private int drawnTint;\n", "        private int drawnTint;\n        private final RectF liquidVideoRect = new RectF();\n", "!LiquidGlassSettings"),
    (PLAYER, "                    VideoCopy.keepCopying(this, video);\n", """                    VideoCopy.keepCopying(this, video);
                    if (LiquidGlassPlayer.ENABLED && LiquidGlassPlayer.updateVideoRect(host, video, liquidVideoRect)) {
                        invalidateSelf();
                    }
""", "!LiquidGlassSettings"),
    (PLAYER, "            path.addRoundRect(shape, radii, Path.Direction.CW);",
     "            path.addRoundRect(shape, radii, Path.Direction.CW);\n            LiquidGlassPlayer.setShape(getCallback() instanceof View host ? host : null, shape, radii[0], gradient);"),
    (PLAYER, "                path.addRoundRect(pill.shape, radii, Path.Direction.CW);",
     "                path.addRoundRect(pill.shape, radii, Path.Direction.CW);\n                LiquidGlassPlayer.setShape(container, pill.shape, radii[0], null);"),
    # The rim is also drawn where the video is not copied: beside it, before the first copy and while saving power.
    (PLAYER, "                    && drawBlur(canvas, host);", "                    && (drawBlur(canvas, host) || LiquidGlassPlayer.ENABLED);", "!LiquidGlassSettings"),
    (PLAYER, "glass = shaped && drawBlur(canvas, host);", "glass = shaped && (drawBlur(canvas, host) || LiquidGlassPlayer.ENABLED);", "LiquidGlassSettings"),
    (PLAYER, """                finish.drawClipped(canvas, path, shape, getAlpha(), host.getResources().getDisplayMetrics().density,
                        tint());""", """                final float finishDensity = host.getResources().getDisplayMetrics().density;
                if (!LiquidGlassPlayer.drawFinish(canvas, getAlpha(), finishDensity, tint())) {
                    finish.drawClipped(canvas, path, shape, getAlpha(), finishDensity, tint());
                }"""),
    (PLAYER, "                    finish.drawClipped(canvas, path, pill.shape, pill.finishAlpha, density, tint);",
     """                    if (!LiquidGlassPlayer.drawFinish(canvas, pill.finishAlpha, density, tint)) {
                        finish.drawClipped(canvas, path, pill.shape, pill.finishAlpha, density, tint);
                    }"""),
    # V12.35: leave out the black shape of the app over the lens, and find how dark the app makes the video around the glass.
    (PLAYER, "            super.draw(canvas);\n\n            if (glass) {", """            if (!glass || !LiquidGlassPlayer.drawBackground(canvas, getDrawable())) {
                super.draw(canvas);
            }

            if (glass) {""", "!LiquidGlassSettings"),
    (PLAYER, "            super.draw(canvas);\n\n            if (shaped && liquid) {", """            if (!glass || !LiquidGlassPlayer.drawBackground(canvas, getDrawable())) {
                super.draw(canvas);
            }

            if (shaped && liquid) {""", "LiquidGlassSettings"),
    # The glass of the heatmap (since v2.9.0-dev.2) follows the official setting only. ENABLED is also true for our
    # buttons, which would turn it on, with copies of the video of its own, for those who did not ask for it.
    (PLAYER, """    public static void onDrawHeatmap(View heatmap) {
        if (!ENABLED) {
""", """    public static void onDrawHeatmap(View heatmap) {
        if (!ENABLED || !Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()) {
""", "public static void onDrawHeatmap("),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/CustomPlayerOverlayOpacityPatch.java", "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);",
     "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);\n        LiquidGlassPlayer.onScrim(scrimOverlay);"),
    # V12.43: glass behind the buttons at the top of the player.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/HidePlayerOverlayButtonsPatch.java", """                    pill.update(controlsLayout);
                }
""", """                    pill.update(controlsLayout);
                }
                LiquidGlassPlayer.styleTop(controlsLayout);
"""),
    # V12.38: when the miniplayer is closed, YouTube moves the bar out of the screen at once and then slides it in again.
    # Until 2.8.0-dev.6, which never lets it, the official patch only stopped that if the bar is not hidden by scrolling.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java", """    public static boolean disableAutoHidingNavigationBar() {
        return DISABLE_AUTO_HIDE_NAVIGATION_BAR;
""", """    public static boolean disableAutoHidingNavigationBar() {
        return true;
""", "disableAutoHidingNavigationBar"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/PlayerIcons.java", "    public static String shorts(String baseName, String appName) {\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }", "    public static String shorts(String baseName, String appName) {\n        // Shared by both the original constructor wrappers and the attribute-based\n        // wrappers introduced in Morphe v2.6.0-dev.8.\n        if (app.morphe.extension.youtube.patches.LiquidGlassButtons.isPatchIncluded()) {\n            String heart = null;\n            if (baseName.equals(\"morphe_shorts_like\")) heart = \"morphe_shorts_heart\";\n            else if (baseName.equals(\"morphe_shorts_like_fill\")) heart = \"morphe_shorts_heart_fill\";\n            if (heart != null) {\n                String candidate = shorts(SHORTS_STYLE, heart, heart);\n                if (exists(candidate)) return candidate;\n                if (exists(heart + \"_fluent\")) return heart + \"_fluent\";\n                if (exists(heart)) return heart;\n            }\n        }\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (!HIDE_LABELS && !isAnyButtonShown()) {", "            if (!LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown()) {", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (!HIDE_LABELS && !isAnyButtonShown() && !isViewCountShown()) {", "            if (!LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown() && !isViewCountShown()) {", "private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;\n                LiquidGlassButtons.onShortsFrame(scan);\n                if (!scan && LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown()) {\n                    for (Column column : columns.values()) column.updateGlass();\n                    return true;\n                }", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;\n                LiquidGlassButtons.onShortsFrame(scan);\n                if (!scan && LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown() && !isViewCountShown()) {\n                    for (Column column : columns.values()) column.updateGlass();\n                    return true;\n                }", "private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "        private static LinearLayout createLayout(Context context) {", "        private static LinearLayout createLayout(Context context) {\n            if (LiquidGlassButtons.isPatchIncluded() && !isAnyButtonShown()) return null;", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            cell.addView(createIcon(context, button.iconName()), new LinearLayout.LayoutParams(ICON_SIZE, ICON_SIZE));", "            cell.addView(createIcon(context, button.iconName()), new LinearLayout.LayoutParams(ICON_SIZE, ICON_SIZE));\n            LiquidGlassButtons.styleShorts(cell, cell.getChildAt(0));", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            cell.setOnClickListener(v -> button.onClick().run());\n\n            TypedValue background = new TypedValue();\n            if (context.getTheme().resolveAttribute(\n                    android.R.attr.selectableItemBackgroundBorderless, background, true)) {\n                cell.setBackgroundResource(background.resourceId);\n            }\n            return cell;", "            cell.setOnClickListener(v -> button.onClick().run());\n\n            TypedValue background = new TypedValue();\n            if (context.getTheme().resolveAttribute(\n                    android.R.attr.selectableItemBackgroundBorderless, background, true)) {\n                cell.setBackgroundResource(background.resourceId);\n            }\n            LiquidGlassButtons.styleShorts(cell, cell.getChildAt(0));\n            return cell;", "private static boolean isViewCountShown() {"),
    # The parent of a like animation that is larger than the icon has the icon's size and place. Since v2.8.0-dev.2
    # findIcon() returns the animation itself.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "    private static boolean extendsPastParent(View view, View parent) {", """    /** The whole view if the view draws no icon itself. Rect or RectF, depending on the upstream version. */
    static RectF findGlassIconBounds(View icon) {
        return new RectF(getIconBounds(icon));
    }

    static View findGlassIcon(View view) {
        View icon = findIcon(view);
        return icon != view && icon instanceof ImageView && icon.getParent() instanceof View parent
                && parent != view && extendsPastParent(icon, parent) ? parent : icon;
    }

    private static boolean extendsPastParent(View view, View parent) {"""),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "        private final WeakReference<ViewGroup> overlayRef;", "        private final WeakReference<ViewGroup> overlayRef;\n        private final LiquidGlassButtons.ShortsLayer liquidGlassLayer;\n\n        void updateGlass() {\n            if (liquidGlassLayer != null) liquidGlassLayer.updateGeometry();\n        }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            overlayRef = new WeakReference<>(overlay);", "            overlayRef = new WeakReference<>(overlay);\n            liquidGlassLayer = LiquidGlassButtons.isPatchIncluded()\n                    ? new LiquidGlassButtons.ShortsLayer(overlay) : null;"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (child.getId() == OVERLAY_CONTAINER_ID && child instanceof FrameLayout overlay) {\n                overlays.add(overlay);\n            } else if (child instanceof ViewGroup childGroup) {", "            if (child.getId() == OVERLAY_CONTAINER_ID && child instanceof FrameLayout overlay) {\n                overlays.add(overlay);\n            } else if (child instanceof ViewGroup childGroup) {\n                if (LiquidGlassButtons.isPatchIncluded()) LiquidGlassButtons.notePostRoot(childGroup);"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "        private void setButtons(ViewGroup overlay, List<View> buttons) {", "        private void setButtons(ViewGroup overlay, List<View> buttons) {\n            if (liquidGlassLayer != null) {\n                liquidGlassLayer.scan(overlay, buttons);\n            }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (layout == null) {\n                return;\n            }", "            updateGlass();\n            if (layout == null) {\n                return;\n            }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java", "                toolbarCastButtonViews.add(view);", "                toolbarCastButtonViews.add(view);\n                LiquidGlassButtons.styleToolbar(view);"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/dev/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/dev/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/main/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/main/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) return version;", "        if (hasFetchedPatchersVersion()) return version;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            latestPatchesVersion = version;", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            if (parseBundleVersion(version) == null) return null;\n            latestPatchesVersion = version;", '!static String parseVersion(JSONObject json)'),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) {\n            latestPatchesVersion = version;", "        if (parseBundleVersion(version) == null) return null;\n        if (version != null) {\n            latestPatchesVersion = version;", "static String parseVersion(JSONObject json)"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;", "    // Custom bundle versions are numeric x.y.z or x.y.z-dev.n; stable is newer\n    // than a prerelease with the same numeric core. Unknown versions are not updates.\n    @Nullable\n    private static int[] parseBundleVersion(String version) {\n        if (version == null) return null;\n        java.util.regex.Matcher matcher = java.util.regex.Pattern\n                .compile(\"^v?([0-9]+)\\\\.([0-9]+)\\\\.([0-9]+)(?:-dev\\\\.([0-9]+))?$\")\n                .matcher(version);\n        if (!matcher.matches()) return null;\n        try {\n            return new int[]{Integer.parseInt(matcher.group(1)),\n                    Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)),\n                    matcher.group(4) == null ? 1 : 0,\n                    matcher.group(4) == null ? 0 : Integer.parseInt(matcher.group(4))};\n        } catch (NumberFormatException ex) {\n            return null;\n        }\n    }\n\n    @Nullable\n    static Integer compareBundleVersions(String remote, String installed) {\n        int[] a = parseBundleVersion(remote);\n        int[] b = parseBundleVersion(installed);\n        if (a == null || b == null) return null;\n        for (int i = 0; i < a.length; i++) {\n            if (a[i] != b[i]) return Integer.compare(a[i], b[i]);\n        }\n        return 0;\n    }\n\n    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/MorpheAboutPreference.java", "        if (currentVersion != null) {\n            if (appPatchesVersion.equalsIgnoreCase(currentVersion)) {", "        Integer comparison = AboutRoutes.compareBundleVersions(currentVersion, appPatchesVersion);\n        if (comparison != null) {\n            if (comparison <= 0) {"),
    (MENU, "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : cornerRadiusOf(originalBackground));", "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : GlassDrawable.liquidRadius(cornerRadiusOf(originalBackground)));"),
    (MENU, "                final float radius = fillOutline.getRadius();", "                final float radius = GlassDrawable.liquidRadius(fillOutline.getRadius());"),
    (MENU, "        GlassDrawable(float radius) {", "        static float liquidRadius(float radius) {\n            return LiquidGlassMenuStyle.isPatchIncluded() && radius>0f ? Math.max(radius,Dim.dp(18)) : radius;\n        }\n\n        GlassDrawable(float radius) {"),
    (MENU, "            fill.setColor(blendWithWhite(background, dark ? 0.08f : 0.6f));", "            fill.setColor(blendWithWhite(background, liquidStyle ? (dark ? 0.045f : 0.48f) : (dark ? 0.08f : 0.6f)));", '!ColorMix.mix(background'),
    (MENU, "            fill.setColor(ColorMix.mix(background, Color.WHITE, dark ? 0.08f : 0.6f));", "            fill.setColor(ColorMix.mix(background, Color.WHITE, liquidStyle ? (dark ? 0.045f : 0.48f) : (dark ? 0.08f : 0.6f)));", "ColorMix.mix(background"),
    (MENU, "            if (blur != null) {\n                BlurRegion.setBlurRadius(blur, enabled ? blurRadiusPx() : 0);\n            }\n            appBackdrop.setShown(!isSystemBlurred() && view.isAttachedToWindow());", "            // Prefer a real sampled lens only for an eligible separate-window menu.\n            // Preserve the native Morphe/Samsung fallback if the activity is unavailable.\n            boolean custom = LiquidGlassMenuStyle.enabled(view);\n            appBackdrop.setShown((custom || !isSystemBlurred()) && view.isAttachedToWindow());\n            if (blur != null) {\n                BlurRegion.setBlurRadius(blur, enabled && !(custom && appBackdrop.isShown()) ? blurRadiusPx() : 0);\n            }", '!interface BackdropRenderer'),
    # v2.8.0-dev.3: the menus can also be drawn by the renderer of the official "Liquid glass" patch.
    (MENU, """            appBackdrop.setShown((rendererActive || !isSystemBlurred()) && view.isAttachedToWindow());
            final boolean systemBlurred = isSystemBlurred();""", """            // Prefer a real sampled lens only for an eligible separate-window menu.
            // Preserve the native Morphe/Samsung fallback if the activity is unavailable.
            boolean custom = LiquidGlassMenuStyle.enabled(view);
            appBackdrop.setShown((custom || rendererActive || !isSystemBlurred()) && view.isAttachedToWindow());
            final boolean systemBlurred = isSystemBlurred() && !(custom && appBackdrop.isShown());""", "interface BackdropRenderer"),
    (MENU, "            tint.setRoundCorners(top, bottom);\n            view.invalidateOutline();", "            tint.setRoundCorners(top, bottom);\n            appBackdrop.setLiquidCorners(top ? tint.radius : 0f, bottom ? tint.radius : 0f);\n            view.invalidateOutline();"),
    (MENU, "        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);", "        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);\n        private final Paint liquidRim = new Paint(Paint.ANTI_ALIAS_FLAG);\n        private final boolean liquidStyle = LiquidGlassMenuStyle.isPatchIncluded();\n        private final Rect liquidRimBounds = new Rect();\n        private final boolean liquidDark = Utils.isDarkModeEnabled();"),
    (MENU, "            rect.inset(inset, inset);\n            rimPath.reset();", "            if(liquidStyle && !bounds.isEmpty() && !liquidRimBounds.equals(bounds)) {\n                liquidRimBounds.set(bounds);\n                liquidRim.setStyle(Paint.Style.STROKE);\n                liquidRim.setStrokeWidth(Math.max(0.75f,Dim.dp(0.8f)));\n                // One directional rim, not a white outline stacked on a second rim.\n                liquidRim.setShader(new android.graphics.LinearGradient(bounds.left,bounds.top,bounds.right,bounds.bottom,\n                        liquidDark ? new int[]{0xA8FFFFFF,0x42FFFFFF,0x12FFFFFF,0x28FFFFFF,0x78FFFFFF}\n                                : new int[]{0xC0FFFFFF,0x70FFFFFF,0x20000000,0x28FFFFFF,0xA0FFFFFF},\n                        new float[]{0f,0.18f,0.49f,0.77f,1f},android.graphics.Shader.TileMode.CLAMP));\n            }\n            rect.inset(inset, inset);\n            rimPath.reset();"),
    (MENU, "            canvas.drawPath(rimPath, rim);", "            if(liquidStyle && liquidRim.getShader()!=null) canvas.drawPath(rimPath,liquidRim);\n            else canvas.drawPath(rimPath,rim);"),
    (BACKDROP, "    private long shownTime;", "    private long shownTime;\n    private float liquidTop, liquidBottom;\n    private int effectW=-1,effectH=-1;\n    private boolean liquidActive, liquidFailed, liquidOpticsLogged;\n    private long lastRecord=-10000L;\n    private final Rect recordedBounds=new Rect();\n    private int recordedX,recordedY,recordedAppX,recordedAppY;\n\n    void setLiquidCorners(float top,float bottom) {\n        if(top!=liquidTop||bottom!=liquidBottom){liquidTop=top;liquidBottom=bottom;effectW=-1;}\n    }", '!drawnAppToMenu'),
    (BACKDROP, "    private long shownTime;", "    private long shownTime;\n    private float liquidTop, liquidBottom;\n    private int effectW=-1,effectH=-1;\n    private boolean liquidActive, liquidFailed, liquidOpticsLogged;\n    private long lastRecord=-10000L;\n    private final Rect recordedBounds=new Rect();\n    private final Matrix recordedAppToMenu=new Matrix();\n\n    void setLiquidCorners(float top,float bottom) {\n        if(top!=liquidTop||bottom!=liquidBottom){liquidTop=top;liquidBottom=bottom;effectW=-1;}\n    }", 'drawnAppToMenu'),
    (BACKDROP, "    private void setRenderEffect() {\n        if (blurRadius > 0) {\n            node.setRenderEffect(RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP));\n        }\n    }", "    private void setRenderEffect() {\n        RenderEffect base=blurRadius>0?RenderEffect.createBlurEffect(blurRadius,blurRadius,Shader.TileMode.CLAMP):null;\n        Rect b=getBounds();\n        if(liquidActive && !liquidFailed && b.width()>0 && b.height()>0){\n            try {\n                // Preserve the user setting with shallower diffusion for V11.2 clear glass.\n                float opticalBlur=blurRadius*0.40f;\n                RenderEffect clear=opticalBlur>0?RenderEffect.createBlurEffect(opticalBlur,opticalBlur,Shader.TileMode.CLAMP):null;\n                node.setRenderEffect(LiquidGlassMenuStyle.Optics.effect(b.width(),b.height(),liquidTop,liquidBottom,menu.getResources().getDisplayMetrics().density,clear));\n                effectW=b.width();effectH=b.height();\n                if(!liquidOpticsLogged){\n                    liquidOpticsLogged=true;\n                    android.util.Log.d(\"LiquidGlassNavigation\",\"V11.4 menu optics effect created\");\n                }\n                return;\n            } catch(RuntimeException|LinkageError ex){\n                liquidFailed=true;\n                android.util.Log.w(\"LiquidGlassNavigation\",\"Menu optics fallback\",ex);\n            }\n        }\n        node.setRenderEffect(base);\n        effectW=b.width();effectH=b.height();\n    }"),
    (BACKDROP, "            app = null;\n            return;", "            app = null;\n            if(LiquidGlassMenuStyle.isPatchIncluded()){\n                node.discardDisplayList();lastRecord=-10000L;effectW=-1;liquidActive=false;\n            }\n            return;", '!drawnAppToMenu'),
    (BACKDROP, "            app = null;\n            if (tint.drawnByRenderer) {", "            app = null;\n            if(LiquidGlassMenuStyle.isPatchIncluded()){\n                node.discardDisplayList();lastRecord=-10000L;effectW=-1;liquidActive=false;\n            }\n            if (tint.drawnByRenderer) {", "drawnAppToMenu"),
    (BACKDROP, "            shownTime = SystemClock.uptimeMillis();", "            shownTime = SystemClock.uptimeMillis();\n            liquidActive=LiquidGlassMenuStyle.enabled(menu);\n            effectW=-1;lastRecord=-10000L;"),
    (BACKDROP, "        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", "        long now=SystemClock.uptimeMillis();\n        boolean eligible=LiquidGlassMenuStyle.enabled(menu);\n        if(eligible!=liquidActive){liquidActive=eligible;effectW=-1;}\n        boolean changed=!recordedBounds.equals(bounds)||recordedX!=drawnLocation[0]||recordedY!=drawnLocation[1]\n                ||recordedAppX!=appLocation[0]||recordedAppY!=appLocation[1];\n        boolean refresh=!liquidActive||changed||!node.hasDisplayList()||now-lastRecord>=50L;\n        if(refresh){\n        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", '!drawnAppToMenu'),
    (BACKDROP, "        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", "        long now=SystemClock.uptimeMillis();\n        boolean eligible=LiquidGlassMenuStyle.enabled(menu);\n        if(eligible!=liquidActive){liquidActive=eligible;effectW=-1;}\n        boolean changed=!recordedBounds.equals(bounds)||!recordedAppToMenu.equals(appToMenu);\n        boolean refresh=!liquidActive||changed||!node.hasDisplayList()||now-lastRecord>=50L;\n        if(refresh){\n        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", 'drawnAppToMenu'),
    (BACKDROP, "        if (GlassBackdrop.RENEW_BLUR_AFTER_RECORDING) setRenderEffect();", "        recordedBounds.set(bounds);recordedX=drawnLocation[0];recordedY=drawnLocation[1];\n        recordedAppX=appLocation[0];recordedAppY=appLocation[1];lastRecord=now;\n        }\n        if(effectW!=bounds.width()||effectH!=bounds.height()||(refresh&&GlassBackdrop.RENEW_BLUR_AFTER_RECORDING))setRenderEffect();", '!drawnAppToMenu'),
    (BACKDROP, "        if (GlassBackdrop.RENEW_BLUR_AFTER_RECORDING) setRenderEffect();", "        recordedBounds.set(bounds);recordedAppToMenu.set(appToMenu);lastRecord=now;\n        }\n        if(effectW!=bounds.width()||effectH!=bounds.height()||(refresh&&GlassBackdrop.RENEW_BLUR_AFTER_RECORDING))setRenderEffect();", 'drawnAppToMenu'),
    (GLASS, "    public void onSelectedTabChanged() {", """    public void onSelectedTabChanged() {
        if (liquidGlassEnabled && liquidTouch) {
            indicatorAnimator.cancel();
            long now=android.os.SystemClock.uptimeMillis();
            if(now-liquidLastTabChange<220L) liquidRapidUntil=now+350L;
            liquidLastTabChange=now;
            view.removeCallbacks(liquidHoldEnd);
            liquidHoldCenter=Float.NaN;
            liquidBeginMotion(now);
            invalidateSelf();
            return;
        }"""),
    (GLASS, "public void invalidateDrawable(@NonNull Drawable who) {", """public void invalidateDrawable(@NonNull Drawable who) {
            markLiquidNativeDirty();"""),
    (GLASS, "public void setAppBackground(@Nullable Drawable background) {", """public void setAppBackground(@Nullable Drawable background) {
        markLiquidBackgroundChanged();"""),
    (GLASS, "for (int i = SHADOW_LAYERS; i >= 1; i--) {", """for (int i = liquidGlassEnabled && view.getClipToOutline() ? 0 : SHADOW_LAYERS; i >= 1; i--) {"""),
    (YT, "        CapsuleHost capsuleHost = new CapsuleHost(pivotBar);", """        CapsuleHost capsuleHost = new CapsuleHost(pivotBar);
        final LiquidGlassTabClip liquidTabClip = new LiquidGlassTabClip();
        pivotBar.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) {
                liquidTabClip.clear();
                GlassCapsuleDrawable old=currentDrawable.get();
                if (old!=null && v.getBackground()==old) old.resetLiquidMotion();
                clearLiquidGesture(v);
                if (v == currentPivotBar.get()) liquidResetHidden();
            }
        });"""),
    (YT, "            if (layoutChanged && skippedFrames[0] < 2) {", """            // Clip the entire PivotBar render node: background, children, foreground,
            // and the bar's own overlay. A child-only outline misses native pressed effects.
            try {
                if (liquidGlassActive() && pivotBar.getBackground() == glass
                        && pivotBar.isAttachedToWindow()) {
                    liquidTabClip.sync(pivotBar, capsuleHost, glass.getBounds());
                } else {
                    liquidTabClip.clear();
                }
            } catch (Exception ex) {
                liquidTabClip.clear();
                Logger.printException(() -> "Liquid Glass capsule clip failure", ex);
            }
            if (layoutChanged && skippedFrames[0] < 2) {"""),
    (FRAGMENT, """    @Override
    protected void initialize() {""", """    // Runtime-only preference: no additional Android resource IDs or XML declarations.
    private void addLiquidGlassPreference() {
        if (!app.morphe.extension.youtube.patches.YouTubeGlassNavigationBar.isPatchIncluded()) return;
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
    # The official "Liquid glass" patch (v2.8.0-dev.3) and ours draw the same bar and the same menus. If both are
    # included, ours draws them and the official one keeps the miniplayer and the thumbnail badges.
    (OFFICIAL, "        return isPatchIncluded() && enabled && applyNavbar;", """        return isPatchIncluded() && enabled && applyNavbar
                && !(app.morphe.extension.youtube.patches.YouTubeGlassNavigationBar.isPatchIncluded()
                && Settings.LIQUID_GLASS_ENABLED.get());""", "enabled && applyNavbar"),
    (OFFICIAL, "        return isPatchIncluded() && enabled && applyMenus;", """        return isPatchIncluded() && enabled && applyMenus
                && !app.morphe.extension.shared.patches.glassmenus.LiquidGlassMenuStyle.isPatchIncluded();""", "enabled && applyMenus"),
    # Since v2.9.0-dev.2 it reads its settings directly.
    (OFFICIAL, "        return isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR);", """        return isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR)
                && !(app.morphe.extension.youtube.patches.YouTubeGlassNavigationBar.isPatchIncluded()
                && Settings.LIQUID_GLASS_ENABLED.get());""", "!enabled && applyNavbar"),
    (OFFICIAL, "        return isActive(Settings.LIQUID_GLASS_MENUS);", """        return isActive(Settings.LIQUID_GLASS_MENUS)
                && !app.morphe.extension.shared.patches.glassmenus.LiquidGlassMenuStyle.isPatchIncluded();""", "!enabled && applyMenus"),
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
    (YT, "    static boolean isEnabled() {", """    // Liquid Glass Navigation: set true only when the optional patch is selected.
    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false;
    }

    static boolean isEnabled() {"""),
    (YT, "        currentDrawable = new WeakReference<>(glass);", """        if (liquidGlassActive()) {
            int[] p = liquidGlassParameters();
            glass.configureLiquidGlass(p,
                    Settings.LIQUID_GLASS_POWER_SAVER.get(), Settings.LIQUID_GLASS_TOUCH.get(), Settings.LIQUID_GLASS_QUALITY.get().ordinal());
            glass.setLiquidGlassEnabled(true);
        }
        liquidResetHidden();
        currentDrawable = new WeakReference<>(glass);"""),
    (GLASS, "    private final Host host;", """    private final Host host;
    private boolean liquidGlassEnabled;
    private boolean liquidGlassFailed;
    private float liquidBlur = 2.8f, liquidRefraction = 1f, liquidOpacity = 0.25f, liquidHighlight = 1f;
    private boolean liquidAutoPower = true, liquidTouch = true;
    private int liquidQuality = 1;
    private final LiquidGlassMotion liquidMotion = new LiquidGlassMotion();
    private boolean liquidTracking;
    private float liquidDragCenter;

    public void configureLiquidGlass(float blur, float refraction, float opacity, float highlight, boolean power, boolean touch, int quality) {
        liquidBlur = Math.max(0f,Math.min(10f,blur));
        liquidRefraction = Math.max(0f,Math.min(1.54f,refraction));
        liquidOpacity = Math.max(0f,Math.min(1f,opacity));
        liquidHighlight = Math.max(0f,Math.min(2.5f,highlight));
        liquidAutoPower = power;
        liquidTouch = touch;
        liquidQuality = Math.max(0,Math.min(2,quality));
        if (android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).configure(liquidBlur, liquidRefraction, liquidHighlight, liquidOpacity, liquidQuality);
        }
    }

    /** V12.44: the four settings in percent (blur, refraction, opacity, reflection), for the bar and for its preview. */
    public void configureLiquidGlass(int[] p, boolean power, boolean touch, int quality) {
        configureLiquidGlass(p[0]/10f, p[1]/65f, p[2]/100f, p[3]/40f, power, touch, quality);
    }
    private long liquidPowerCheck = -10000L;
    private boolean liquidPowerSave;

    private boolean liquidPowerSaving() {
        if (!liquidAutoPower) return false;
        long now = android.os.SystemClock.uptimeMillis();
        if (now-liquidPowerCheck >= 1000L) {
            liquidPowerCheck = now;
            android.os.PowerManager pm = (android.os.PowerManager) view.getContext()
                    .getSystemService(android.content.Context.POWER_SERVICE);
            liquidPowerSave = pm != null && (pm.isPowerSaveMode()
                    || (android.os.Build.VERSION.SDK_INT >= 29
                    && pm.getCurrentThermalStatus() >= android.os.PowerManager.THERMAL_STATUS_SEVERE));
        }
        return liquidPowerSave;
    }

    private boolean liquidDark() {
        return Utils.isDarkModeEnabled() || style == STYLE_DARK_PLAYER;
    }
    private final Paint liquidOpticsPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF liquidOpticsBounds = new RectF();
    private final RectF liquidSelectedBounds = new RectF();
    private float liquidPress;
    private boolean liquidMotionFast, liquidRestorePosted, liquidWasMoving;
    private long liquidLastTabChange=-10000L, liquidRapidUntil, liquidQuietUntil;
    private final Runnable liquidRestore = this::liquidRestoreFrame;

    private void liquidRestoreFrame() {
        liquidRestorePosted=false;
        if(liquidGlassEnabled && view.isAttachedToWindow() && view.isShown()) invalidateSelf();
    }

    private void liquidCancelRestore() {
        if(liquidRestorePosted){
            view.removeCallbacks(liquidRestore);
            liquidRestorePosted=false;
        }
    }

    private void liquidBeginMotion(long now) {
        liquidCancelRestore();
        liquidMotionFast=true;
        liquidQuietUntil=now+100L;
    }

    private void liquidUpdateMotionMode(long now,boolean animate) {
        boolean moving=animate&&(liquidTracking||liquidMotion.isMoving());
        if(!animate){
            liquidCancelRestore();
            liquidMotionFast=false;liquidWasMoving=false;
            liquidQuietUntil=0L;
            return;
        }
        if(moving){
            liquidCancelRestore();
            liquidMotionFast=true;
            liquidWasMoving=true;
            if(liquidMotion.isMoving())view.postInvalidateOnAnimation();
            return;
        }
        if(liquidWasMoving){
            liquidWasMoving=false;
            if(now<liquidRapidUntil) liquidQuietUntil=Math.max(liquidQuietUntil,now+90L);
        }
        liquidMotionFast=now<liquidQuietUntil;
        if(liquidMotionFast){
            if(!liquidRestorePosted){
                liquidRestorePosted=true;
                view.postDelayed(liquidRestore,Math.max(1L,liquidQuietUntil-now));
            }
        } else liquidCancelRestore();
    }
    private final android.graphics.Matrix liquidGradientMatrix = new android.graphics.Matrix();
    private final float[] liquidGradientValues = new float[9];
    private static final int[] LIQUID_RIM_COLORS = {0xB0FFFFFF,0x35FFFFFF,0x08FFFFFF,0x25FFFFFF,0x90FFFFFF};
    private static final float[] LIQUID_RIM_STOPS = {0f,0.22f,0.5f,0.78f,1f};
    private LinearGradient liquidOpticsGradient, liquidSelectedGradient;
    private final RectF liquidGradientBounds = new RectF();
    private final RectF liquidSelectedGradientBounds = new RectF();
    // V10.7: static glass over the dark Shorts player. Unit vertical gradient mapped by matrix;
    // no capture, no RuntimeShader, no allocation per frame.
    private static final int[] LIQUID_PLAYER_COLORS = {0x2EFFFFFF,0x12FFFFFF,0x08FFFFFF,0x0AFFFFFF,0x1CFFFFFF};
    private static final float[] LIQUID_PLAYER_STOPS = {0f,0.38f,0.62f,0.86f,1f};
    private LinearGradient liquidPlayerGradient;
    private final RectF liquidPlayerBounds = new RectF();
    private final android.graphics.Matrix liquidPlayerMatrix = new android.graphics.Matrix();
    // V12.15: YTXTube-style press glow. A soft additive white spot (radius 1.5x bar height,
    // smoothstep falloff) at the touch point plus a faint flat lift, faded by the press spring.
    // Unit radial gradient mapped by matrix; no RuntimeShader, capture or per-frame allocation.
    private static final int[] LIQUID_GLOW_COLORS = {0xFFFFFFFF,0xFFFFFFFF,0xD7FFFFFF,0x80FFFFFF,0x28FFFFFF,0x00FFFFFF};
    private static final float[] LIQUID_GLOW_STOPS = {0f,0.5f,0.625f,0.75f,0.875f,1f};
    private android.graphics.RadialGradient liquidGlowGradient;
    private final android.graphics.Matrix liquidGlowMatrix = new android.graphics.Matrix();
    private final Paint liquidGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float liquidGlowX = -1f, liquidGlowMatrixX = Float.NaN, liquidGlowMatrixY, liquidGlowMatrixR;

    // V12.24: a press on another tab moves the one pill there, instead of lighting up both tabs.
    // It stays there after the finger is up until the app selects the tab, or goes back.
    private static final long LIQUID_HOLD_AFTER_UP = 600L;
    private float liquidHoldCenter = Float.NaN;
    private final Runnable liquidHoldEnd = () -> liquidHold(Float.NaN);

    /** @param center The center of the pressed tab in the bar, or NaN for the selected tab. */
    public void liquidHold(float center) {
        view.removeCallbacks(liquidHoldEnd);
        if (!liquidGlassEnabled || !liquidTouch || Float.compare(center, liquidHoldCenter) == 0) return;
        liquidHoldCenter = center;
        liquidBeginMotion(android.os.SystemClock.uptimeMillis());
        invalidateSelf();
    }

    public void liquidTouchPosition(int action,float x) {
        if (!liquidGlassEnabled || !liquidTouch) return;
        if (action == android.view.MotionEvent.ACTION_UP) {
            if (!Float.isNaN(liquidHoldCenter)) {
                view.removeCallbacks(liquidHoldEnd);
                view.postDelayed(liquidHoldEnd, LIQUID_HOLD_AFTER_UP);
            }
        } else if (action == android.view.MotionEvent.ACTION_CANCEL
                || action == android.view.MotionEvent.ACTION_POINTER_DOWN) {
            liquidHold(Float.NaN);
        }
        if (action == android.view.MotionEvent.ACTION_DOWN) {
            liquidTracking=false;
            liquidGlowX=x;
            liquidBeginMotion(android.os.SystemClock.uptimeMillis());
            liquidMotion.press(true);
        } else if (action == android.view.MotionEvent.ACTION_MOVE) {
            liquidTracking=true;
            liquidDragCenter=x;
            liquidGlowX=x;
        } else if (action == android.view.MotionEvent.ACTION_UP
                || action == android.view.MotionEvent.ACTION_CANCEL
                || action == android.view.MotionEvent.ACTION_POINTER_DOWN) {
            liquidTracking=false;
            liquidMotion.press(false);
        }
        invalidateSelf();
    }

    public void resetLiquidMotion() {
        liquidTracking=false;
        view.removeCallbacks(liquidHoldEnd);
        liquidHoldCenter=Float.NaN;
        liquidPress=0f;
        liquidMotion.reset();
        liquidCancelRestore();
        liquidMotionFast=false;liquidWasMoving=false;
        liquidQuietUntil=0L;liquidRapidUntil=0L;liquidLastTabChange=-10000L;
    }

    private float liquidProgress() {
        return liquidTouch ? liquidPress : 0f;
    }
    // Keep the API-33 implementation lazy.
    private Object liquidGlassRenderer;

    private void markLiquidNativeDirty() {
        if (liquidGlassEnabled && android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).invalidateNative();
        }
    }

    private void markLiquidBackgroundChanged() {
        if (liquidGlassEnabled && android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).onAppBackgroundChanged();
        }
    }

    private float liquidVisualScale = 1f, liquidVisualPivotX, liquidVisualPivotY;

    /** V12.25: the bar is shown at this scale by a draw-only matrix. V12.25.1: without drawing the bar again. */
    public void liquidVisualScale(float scale, float pivotX, float pivotY) {
        liquidVisualScale = scale;
        liquidVisualPivotX = pivotX;
        liquidVisualPivotY = pivotY;
        if (android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).setVisualScale(scale, pivotX, pivotY);
        }
    }

    /** Draws the bar once with the page that is behind it now. */
    public void liquidRefresh() {
        if (android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).refreshBackdrop();
        }
        invalidateSelf();
    }

    /** V10.5: one redraw after a frame drawn while the bar was off-screen. Called from pre-draw. */
    public void liquidRedrawIfStale() {
        if (liquidGlassEnabled && !liquidGlassFailed && android.os.Build.VERSION.SDK_INT >= 33
                && liquidGlassRenderer != null
                && ((LiquidGlassRenderer) liquidGlassRenderer).needsVisibleRedraw(view)) {
            invalidateSelf();
        }
    }

    public void setLiquidGlassEnabled(boolean enabled) {
        liquidGlassEnabled = enabled;
        if (enabled) {
            android.util.Log.i("LiquidGlassNavigation", "v10.2 optional patch active");
            // Custom motion uses a damped physical spring rather than a time interpolator.
        }
        invalidateSelf();
    }

    private boolean drawLiquidGlass(Canvas canvas, Drawable background, float radius) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || !canvas.isHardwareAccelerated() || getBounds().isEmpty() || liquidPowerSaving()) return false;
        try {
            if (liquidGlassRenderer == null) liquidGlassRenderer = new LiquidGlassRenderer(liquidBlur, liquidRefraction, liquidHighlight, liquidOpacity, liquidQuality);
            ((LiquidGlassRenderer) liquidGlassRenderer).setVisualScale(liquidVisualScale, liquidVisualPivotX, liquidVisualPivotY);
            return ((LiquidGlassRenderer) liquidGlassRenderer).draw(canvas, background, view, getBounds(), capsule, radius, liquidDark(), liquidTouch && (liquidTracking || liquidMotionFast),
                    liquidTouch && android.os.SystemClock.uptimeMillis()<liquidRapidUntil);
        } catch (RuntimeException | LinkageError error) {
            liquidGlassFailed = true;
            liquidGlassRenderer = null;
            android.util.Log.w("LiquidGlassNavigation", "Backdrop lens fallback", error);
            return false;
        }
    }

    private void resetLiquidFrame() {
        if (liquidGlassEnabled && android.os.Build.VERSION.SDK_INT >= 33
                && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).reset();
        }
    }

    private boolean drawLiquidSelection(Canvas canvas, RectF rect, float radius, float progress) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || liquidGlassRenderer == null || liquidPowerSaving()) return false;
        try {
            return ((LiquidGlassRenderer) liquidGlassRenderer).drawSelection(canvas, getBounds(), rect, radius, progress);
        } catch (RuntimeException | LinkageError error) {
            liquidGlassFailed = true;
            liquidGlassRenderer = null;
            android.util.Log.w("LiquidGlassNavigation", "Selection lens fallback", error);
            return false;
        }
    }

    // LiquidBottomTabs uses one thin (0.5dp) directional highlight, not multiple rims.
    private void drawLiquidOptics(Canvas canvas, RectF rect, float radius, boolean selected) {
        if (!liquidGlassEnabled || liquidHighlight <= 0f || rect.width() <= 0 || rect.height() <= 0) return;
        // V12.13: the selected pill's rim stays soft at rest and brightens while held.
        // V12.23: dark theme follows the reference photos: no rim on the resting pill, a faint one on the bar.
        final boolean flat = liquidDark() && style != STYLE_DARK_PLAYER;
        final float progress = selected ? (flat ? 0.5f*liquidProgress() : 0.55f + 0.45f*liquidProgress()) : (flat ? 0.5f : 1f);
        if (progress <= 0.005f) return;
        final float density = view.getResources().getDisplayMetrics().density;
        final float edge = Math.max(0.6f, (selected ? 0.85f : 0.5f) * density);
        RectF cachedBounds = selected ? liquidSelectedGradientBounds : liquidGradientBounds;
        LinearGradient gradient = selected ? liquidSelectedGradient : liquidOpticsGradient;
        if (gradient == null) {
            gradient = new LinearGradient(0f,0f,1f,0f,LIQUID_RIM_COLORS,LIQUID_RIM_STOPS,Shader.TileMode.CLAMP);
            if(selected) liquidSelectedGradient=gradient;
            else liquidOpticsGradient=gradient;
            cachedBounds.setEmpty();
        }
        if (!cachedBounds.equals(rect)) {
            cachedBounds.set(rect);
            // Uniform scale + rotation maps the unit gradient to the same diagonal.
            // Update the matrix rather than allocating a new gradient/arrays each frame.
            float w=rect.width(),h=rect.height();
            liquidGradientValues[0]=w;liquidGradientValues[1]=-h;liquidGradientValues[2]=rect.left;
            liquidGradientValues[3]=h;liquidGradientValues[4]=w;liquidGradientValues[5]=rect.top;
            liquidGradientValues[6]=0f;liquidGradientValues[7]=0f;liquidGradientValues[8]=1f;
            liquidGradientMatrix.setValues(liquidGradientValues);
            gradient.setLocalMatrix(liquidGradientMatrix);
        }
        liquidOpticsPaint.setStyle(Paint.Style.STROKE);
        liquidOpticsPaint.setColor(Color.WHITE);
        liquidOpticsPaint.setShader(gradient);
        liquidOpticsPaint.setAlpha(Math.round(255*Math.min(1f,progress*liquidHighlight)));
        liquidOpticsPaint.setStrokeWidth(edge);
        liquidOpticsBounds.set(rect);
        liquidOpticsBounds.inset(edge/2,edge/2);
        canvas.drawRoundRect(liquidOpticsBounds,Math.max(0,radius-edge/2),Math.max(0,radius-edge/2),liquidOpticsPaint);
        liquidOpticsPaint.setShader(null);
    }

    private void drawLiquidPressGlow(Canvas canvas) {
        if (!liquidTouch || android.os.Build.VERSION.SDK_INT < 29 || liquidHighlight <= 0f) return;
        // Read the spring directly: the pill updates liquidPress later in the same frame.
        final float progress = liquidMotion.pressValue();
        if (progress <= 0.01f || capsule.width() <= 0 || capsule.height() <= 0) return;
        // V12.23.1: softer in the dark theme, so the white icon stays readable over bright content.
        final float strength = progress * Math.min(1.25f, liquidHighlight)
                * (liquidDark() && style != STYLE_DARK_PLAYER ? 0.6f : 1f);
        final float r = capsule.height() * 1.5f;
        final float x = Math.max(capsule.left, Math.min(capsule.right,
                liquidGlowX >= 0f ? liquidGlowX : capsule.centerX()));
        final float y = capsule.centerY();
        if (liquidGlowGradient == null) {
            liquidGlowGradient = new android.graphics.RadialGradient(0f,0f,1f,LIQUID_GLOW_COLORS,LIQUID_GLOW_STOPS,Shader.TileMode.CLAMP);
            liquidGlowMatrixX = Float.NaN;
        }
        if (x != liquidGlowMatrixX || y != liquidGlowMatrixY || r != liquidGlowMatrixR) {
            liquidGlowMatrixX = x; liquidGlowMatrixY = y; liquidGlowMatrixR = r;
            liquidGlowMatrix.setScale(r, r);
            liquidGlowMatrix.postTranslate(x, y);
            liquidGlowGradient.setLocalMatrix(liquidGlowMatrix);
        }
        final int save = canvas.save();
        try {
            canvas.clipPath(capsulePath);
            liquidGlowPaint.setBlendMode(android.graphics.BlendMode.PLUS);
            liquidGlowPaint.setStyle(Paint.Style.FILL);
            liquidGlowPaint.setShader(null);
            liquidGlowPaint.setColor(Color.WHITE);
            liquidGlowPaint.setAlpha(Math.round(255 * Math.min(1f, 0.08f * strength)));
            canvas.drawRect(capsule, liquidGlowPaint);
            liquidGlowPaint.setShader(liquidGlowGradient);
            liquidGlowPaint.setAlpha(Math.round(255 * Math.min(1f, 0.15f * strength)));
            canvas.drawRect(capsule, liquidGlowPaint);
            liquidGlowPaint.setShader(null);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    private void drawLiquidTint(Canvas canvas, float radius) {
        boolean dark = liquidDark();
        liquidOpticsPaint.setShader(null);
        liquidOpticsPaint.setStyle(Paint.Style.FILL);
        // The GPU path already tone maps bright/dark images. Keep an opacity floor
        // for native, software and battery-saver fallbacks, even at zero opacity setting.
        boolean rendered = android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null
                && ((LiquidGlassRenderer) liquidGlassRenderer).isReady();
        liquidOpticsPaint.setColor(dark ? 0xFF101010 : 0xFFFAFAFA);
        float tint = rendered ? (dark ? 0.05f : 0.06f) + (liquidOpacity-0.25f)*0.36f : (dark ? 0.58f : 0.62f) + Math.max(0f,liquidOpacity-0.25f)*0.3f;
        float floor = rendered ? 0.04f : (dark ? 0.55f : 0.60f);
        liquidOpticsPaint.setAlpha(Math.round(255*Math.max(floor,scaledAlpha(tint))));
        canvas.drawRoundRect(capsule,radius,radius,liquidOpticsPaint);
    }

    // V10.7: the Shorts player ends above the bar, so there is nothing to refract and the
    // renderer is intentionally not used. A smoky lifted surface with a top specular band
    // and a faint bottom catch light reads as glass over the dark/ambient-glow bar.
    private void drawLiquidPlayerGlass(Canvas canvas, float radius) {
        if (liquidPlayerGradient == null) {
            liquidPlayerGradient = new LinearGradient(0f,0f,0f,1f,LIQUID_PLAYER_COLORS,LIQUID_PLAYER_STOPS,Shader.TileMode.CLAMP);
            liquidPlayerBounds.setEmpty();
        }
        if (!liquidPlayerBounds.equals(capsule)) {
            liquidPlayerBounds.set(capsule);
            liquidPlayerMatrix.setScale(1f,Math.max(1f,capsule.height()));
            liquidPlayerMatrix.postTranslate(0f,capsule.top);
            liquidPlayerGradient.setLocalMatrix(liquidPlayerMatrix);
        }
        liquidOpticsPaint.setStyle(Paint.Style.FILL);
        liquidOpticsPaint.setColor(Color.WHITE);
        liquidOpticsPaint.setShader(liquidPlayerGradient);
        // Default opacity 0.25 -> full gradient; a lower setting makes it clearer.
        liquidOpticsPaint.setAlpha(Math.round(255*Math.max(0.45f,Math.min(1f,0.6f+liquidOpacity*1.6f))));
        canvas.drawRoundRect(capsule,radius,radius,liquidOpticsPaint);
        liquidOpticsPaint.setShader(null);
    }"""),
    # V12.25.1: the bar keeps its place in the layout while it is shrunk away, so the page is not laid
    # out again in the middle of a scroll. The page is already behind the glass bar.
    (NAV, """                if (cancelled) return;
                if (hide) {
                    container.setVisibility(View.GONE);""", """                if (cancelled) return;
                if (hide) {
                    container.setVisibility(liquidShrink ? View.INVISIBLE : View.GONE);"""),
    (NAV, "        animator.addUpdateListener(animation -> drawNavigationBarBlurAgain());", """        // Shrinking does not move the bar over the page, so its blur is drawn again only at the end.
        animator.addUpdateListener(animation -> {
            if (!liquidShrink || (!hide && animation.getAnimatedFraction() >= 1f)) drawNavigationBarBlurAgain();
        });"""),
    (YT, """        pivotBar.getViewTreeObserver().addOnPreDrawListener(() -> {
            boolean layoutChanged = false;""", """        pivotBar.getViewTreeObserver().addOnPreDrawListener(() -> {
            // V12.25.1: nothing to keep up to date while the bar is shrunk away.
            if (liquidHidden >= 1f) return true;
            boolean layoutChanged = false;"""),
    (YT, "import app.morphe.extension.youtube.shared.ShortsPlayerState;\n",
     "import app.morphe.extension.youtube.shared.PlayerType;\nimport app.morphe.extension.youtube.shared.ShortsPlayerState;\n"),
    # V12.25.3: a slightly moving finger hid and showed the bar again and again.
    (NAV, "            if (Math.abs(listScrollDistance) < listScrollTouchSlop) return;",
     "            if (Math.abs(listScrollDistance) < YouTubeGlassNavigationBar.liquidScrollDistance(list, listScrollTouchSlop)) return;"),
    # V12.25.2: the buttons were measured on every frame drawn in the window, while their size only
    # changes with a layout.
    (YT, "        int[] skippedFrames = {0};\n", """        int[] skippedFrames = {0};
        final LiquidMeasure liquidMeasure = new LiquidMeasure();
        liquidWatchPlayer();
        pivotBar.getViewTreeObserver().addOnGlobalLayoutListener(() -> liquidMeasure.laidOut = true);
"""),
    (YT, """                            && bar.getChildAt(0) instanceof ViewGroup tabs) {
""", """                            && bar.getChildAt(0) instanceof ViewGroup tabs && liquidMeasure.isDue(glass)) {
"""),
    (YT, """                        if (buttons.isValid()) {
""", """                        if (buttons.isValid()) {
                            liquidMeasure.done(glass, buttons.views);
"""),
    # V12.25: the upstream hide on scroll keeps its layout, miniplayer and touch handling; only the
    # slide is replaced.
    (NAV, """            if (container.getVisibility() == View.GONE) {
                container.setTranslationY(container.getHeight());
            }
            container.setVisibility(View.VISIBLE);
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(container, View.TRANSLATION_Y,
                hide ? container.getHeight() : 0);
        animator.setDuration(NAVIGATION_BAR_SCROLL_ANIMATION_MILLISECONDS);
""", """            if (container.getVisibility() == View.GONE && !liquidShrink) {
                container.setTranslationY(container.getHeight());
            }
            container.setVisibility(View.VISIBLE);
        }
        ObjectAnimator animator = liquidShrink
                ? ObjectAnimator.ofFloat(container, YouTubeGlassNavigationBar.LIQUID_HIDDEN, hide ? 1f : 0f)
                : ObjectAnimator.ofFloat(container, View.TRANSLATION_Y,
                hide ? container.getHeight() : 0);
        animator.setDuration(NAVIGATION_BAR_SCROLL_ANIMATION_MILLISECONDS);
        if (liquidShrink) animator.setInterpolator(YouTubeGlassNavigationBar.LIQUID_HIDE_INTERPOLATOR);
"""),
    (NAV, """        setBottomUiNavigationBarHeight();

        if (hide) {
            removePageRoom(list, container);""", """        setBottomUiNavigationBarHeight();
        final boolean liquidShrink = YouTubeGlassNavigationBar.liquidShrinksAway(container, hide);

        if (hide) {
            removePageRoom(list, container);"""),
    (NAV, """                container.setTranslationY(0);
                container.setVisibility(View.VISIBLE);
""", """                container.setTranslationY(0);
                YouTubeGlassNavigationBar.liquidResetHidden();
                container.setVisibility(View.VISIBLE);
"""),
    (YT, "                    glass.setAppBackground(null);\n                    pivotBar.setBackground(appBackground[0]);", """                    liquidResetHidden();
                    glass.setAppBackground(null);
                    pivotBar.setBackground(appBackground[0]);"""),
    (NAV, "    public static MotionEvent navigationBarTouched(MotionEvent event) {", """    public static MotionEvent navigationBarTouched(MotionEvent event) {
        MotionEvent liquidEvent=YouTubeGlassNavigationBar.liquidGlassTouch(event,tabLongPressed);
        if(liquidEvent!=event){
            cancelTabLongPress();
            touchedTabRef=new WeakReference<>(null);
            tabLongPressed=false;
            return liquidEvent;
        }""", "!public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {"),
    (NAV, "    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {", """    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {
        MotionEvent liquidEvent=YouTubeGlassNavigationBar.liquidGlassTouch(event,tabLongPressed);
        if(liquidEvent!=event){
            cancelTabLongPress();
            touchedTabRef=new WeakReference<>(null);
            tabLongPressed=false;
            return liquidEvent;
        }""", "public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {"),
    # Only this line: what follows it differs since v2.9.0-dev.1.
    (YT, "                    glass.updateStyle();\n", """                    glass.updateStyle();
                    glass.liquidRedrawIfStale();
"""),
    (YT, "    private YouTubeGlassNavigationBar() {", """    /**
     * V12.25.2: tells when the buttons of the bar are to be measured again: after a layout of the window,
     * when another button is selected, the theme changes or the app replaces the background of a button,
     * and otherwise a few times a second.
     */
    private static final class LiquidMeasure {
        private static final long MAX_AGE_MILLISECONDS = 250;
        boolean laidOut = true;
        private long measured;
        private boolean dark;
        private View selected;
        private List<View> buttons = java.util.Collections.emptyList();

        boolean isDue(GlassCapsuleDrawable glass) {
            if (laidOut || !liquidGlassActive() || dark != glass.isDark() || selected != getSelectedTabView()
                    || android.os.SystemClock.uptimeMillis() - measured >= MAX_AGE_MILLISECONDS) return true;
            for (int i = 0, count = buttons.size(); i < count; i++) {
                if (!(buttons.get(i).getBackground() instanceof GlassCapsuleDrawable.ButtonRipple)) return true;
            }
            return false;
        }

        void done(GlassCapsuleDrawable glass, List<View> measuredButtons) {
            laidOut = false;
            measured = android.os.SystemClock.uptimeMillis();
            dark = glass.isDark();
            selected = getSelectedTabView();
            buttons = measuredButtons;
        }
    }

    private static boolean liquidGlassActive() {
        return isPatchIncluded() && Settings.LIQUID_GLASS_ENABLED.get();
    }

    private static int[] liquidGlassParameters() {
        return switch (Settings.LIQUID_GLASS_PRESET.get()) {
            case CLEAR -> new int[]{16,85,10,64};
            case TINTED -> new int[]{90,45,65,40};
            case CUSTOM -> new int[]{
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_BLUR),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_REFRACTION),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_OPACITY),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_HIGHLIGHT)};
            default -> new int[]{28,65,25,50};
        };
    }

    // V12.25: when the upstream patch hides the bar on scroll, the bar shrinks and fades away
    // instead of sliding out, and grows back when it is shown. Only the drawing is changed: the app
    // finds the touched tab from unscaled tab sizes and screen locations, so View.setScaleX()
    // would make touches select the wrong tab.
    private static final float LIQUID_HIDDEN_SCALE = 0.6f;
    private static final android.graphics.Matrix liquidHideMatrix = new android.graphics.Matrix();
    static final android.view.animation.Interpolator LIQUID_HIDE_INTERPOLATOR =
            new android.view.animation.PathInterpolator(0.3f, 0f, 0.2f, 1f);
    /** 0 is shown at full size, 1 is gone. */
    private static float liquidHidden;
    private static WeakReference<View> liquidHiddenContainer = new WeakReference<>(null);

    static final android.util.Property<View, Float> LIQUID_HIDDEN =
            new android.util.Property<View, Float>(Float.class, "liquidHidden") {
        @Override public Float get(View container) {
            return liquidHidden;
        }
        @Override public void set(View container, Float hidden) {
            liquidShowHidden(container, hidden);
        }
    };

    /**
     * @return If the bar shrinks away or grows back, instead of sliding. A bar that was hidden one way
     *         is always shown again the same way.
     */
    static boolean liquidShrinksAway(View container, boolean hide) {
        if (!hide) {
            if (liquidHidden <= 0f) return false;
            GlassCapsuleDrawable shown = currentDrawable.get();
            if (shown != null) shown.liquidRefresh();
            return true;
        }
        if (!ENABLED || android.os.Build.VERSION.SDK_INT < 29 || !liquidGlassActive()
                || !Settings.LIQUID_GLASS_MINIMIZE.get() || container.getTranslationY() != 0f) return false;
        View bar = currentPivotBar.get();
        GlassCapsuleDrawable glass = currentDrawable.get();
        return bar != null && glass != null && bar.getBackground() == glass && belongsTo(bar, container);
    }

    private static void liquidShowHidden(View container, float hidden) {
        if (android.os.Build.VERSION.SDK_INT < 29) return;
        final boolean growing = hidden > 0f && hidden < liquidHidden;
        liquidHidden = hidden;
        liquidHiddenContainer = new WeakReference<>(container);
        // Shrinks a little before it fades, so the shrinking is seen.
        container.setTransitionAlpha(hidden <= 0.2f ? 1f : Math.max(0f, 1f - (hidden - 0.2f) / 0.8f));
        View bar = currentPivotBar.get();
        if (bar == null) return;
        final float scale = 1f - (1f - LIQUID_HIDDEN_SCALE) * hidden;
        final float pivotX = bar.getWidth() / 2f;
        final float pivotY = bar.getHeight() - bar.getPaddingBottom();
        if (hidden == 0f) {
            bar.setAnimationMatrix(null);
        } else {
            liquidHideMatrix.setScale(scale, scale, pivotX, pivotY);
            bar.setAnimationMatrix(liquidHideMatrix);
        }
        GlassCapsuleDrawable glass = currentDrawable.get();
        if (glass != null) {
            glass.liquidVisualScale(scale, pivotX, pivotY);
            // V12.25.3: the page and the miniplayer move while the bar grows back, so the backdrop of the
            // first frame would stay dark where the miniplayer was. A few redraws, not one per frame.
            final long now = android.os.SystemClock.uptimeMillis();
            if (hidden == 0f || (growing && now - liquidGrowDrawn >= 80L)) {
                liquidGrowDrawn = now;
                glass.liquidRefresh();
            }
        }
    }

    private static long liquidGrowDrawn;

    /** How far a list scrolls one way before the bar is hidden or shown. */
    static int liquidScrollDistance(View list, int touchSlop) {
        if (!liquidGlassActive() || !Settings.LIQUID_GLASS_MINIMIZE.get()) return touchSlop;
        return Math.max(touchSlop, Math.round(32f * list.getResources().getDisplayMetrics().density));
    }

    // V12.25.3: the page behind the bar is hidden, moved and shown again while the player opens, is
    // minimized or closed, and nothing draws the bar again afterwards. Three redraws after the last change.
    private static final long[] LIQUID_SETTLE_DELAYS = {120L, 250L, 400L};
    private static final android.os.Handler liquidSettleHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private static boolean liquidPlayerWatched;
    private static PlayerType liquidPlayerType = PlayerType.NONE;
    private static int liquidSettleStep;
    private static final Runnable LIQUID_SETTLE = YouTubeGlassNavigationBar::liquidSettle;

    private static void liquidSettle() {
        View bar = currentPivotBar.get();
        GlassCapsuleDrawable glass = currentDrawable.get();
        if (bar != null && glass != null && bar.isShown() && liquidHidden == 0f && liquidGlassActive()) {
            glass.liquidRefresh();
        }
        if (++liquidSettleStep < LIQUID_SETTLE_DELAYS.length) {
            liquidSettleHandler.postDelayed(LIQUID_SETTLE, LIQUID_SETTLE_DELAYS[liquidSettleStep]);
        }
    }

    private static void liquidWatchPlayer() {
        if (liquidPlayerWatched || !liquidGlassActive()) return;
        liquidPlayerWatched = true;
        PlayerType.getOnChange().addObserver(type -> liquidSettleHandler.post(() -> {
            final PlayerType old = liquidPlayerType;
            liquidPlayerType = type;
            // The videos that play in the feed do not move the page.
            if (type == PlayerType.INLINE_MINIMAL || old == PlayerType.INLINE_MINIMAL) return;
            liquidSettleHandler.removeCallbacks(LIQUID_SETTLE);
            liquidSettleStep = 0;
            liquidSettleHandler.postDelayed(LIQUID_SETTLE, LIQUID_SETTLE_DELAYS[0]);
        }));
    }

    /** Full size at once. */
    static void liquidResetHidden() {
        if (liquidHidden == 0f) return;
        View container = liquidHiddenContainer.get();
        if (container != null) liquidShowHidden(container, 0f);
        liquidHidden = 0f;
    }

    private static final int[] liquidTouchLocation = new int[2];
    private static final int[] liquidTabLocation = new int[2];
    private static WeakReference<View> liquidGestureBar=new WeakReference<>(null);
    private static WeakReference<View> liquidHoverTab=new WeakReference<>(null);
    private static float liquidStartX,liquidStartY,liquidGrabOffset;
    private static long liquidStartTime;
    private static boolean liquidCandidate,liquidHolding,liquidDragging,liquidSynthetic;
    private static int liquidGestureGeneration;

    private static void clearLiquidGesture(View bar) {
        if(liquidGestureBar.get()!=bar)return;
        liquidCandidate=false;liquidDragging=false;liquidHolding=false;
        liquidHoverTab.clear();liquidGestureBar.clear();
        liquidGestureGeneration++;
    }

    private static boolean belongsTo(View tab,View bar) {
        android.view.ViewParent parent=tab.getParent();
        while(parent instanceof View v){
            if(v==bar)return true;
            parent=v.getParent();
        }
        return false;
    }

    /** Only regular navigation destinations, not action buttons. */
    private static boolean liquidIsDestination(NavigationButton button) {
        return button==NavigationButton.HOME || button==NavigationButton.SHORTS
                || button==NavigationButton.SUBSCRIPTIONS || button==NavigationButton.LIBRARY
                || button==NavigationButton.NOTIFICATIONS;
    }

    private static boolean liquidIsTab(View view) {
        synchronized(tabViews){
            for(java.util.Map.Entry<NavigationButton,WeakReference<View>> entry:tabViews.entrySet()){
                if(entry.getValue().get()==view)return liquidIsDestination(entry.getKey());
            }
        }
        return false;
    }

    private static View liquidTabAt(View bar,float rawX,float rawY) {
        synchronized(tabViews){
            for(java.util.Map.Entry<NavigationButton,WeakReference<View>> entry:tabViews.entrySet()){
                if(!liquidIsDestination(entry.getKey()))continue;
                View tab=entry.getValue().get();
                if(tab==null||!tab.isShown()||!tab.isEnabled()||!belongsTo(tab,bar))continue;
                tab.getLocationOnScreen(liquidTabLocation);
                if(rawX>=liquidTabLocation[0]&&rawX<liquidTabLocation[0]+tab.getWidth()
                        &&rawY>=liquidTabLocation[1]&&rawY<liquidTabLocation[1]+tab.getHeight())return tab;
            }
        }
        return null;
    }

    private static android.view.MotionEvent cancelLiquidTouch(android.view.MotionEvent event){
        android.view.MotionEvent cancel=android.view.MotionEvent.obtain(event);
        cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);
        return cancel;
    }

    static android.view.MotionEvent liquidGlassTouch(android.view.MotionEvent event,boolean longPressed) {
        if(liquidSynthetic||!liquidGlassActive()||!Settings.LIQUID_GLASS_TOUCH.get())return event;
        GlassCapsuleDrawable drawable=currentDrawable.get();
        View bar=currentPivotBar.get();
        if(drawable==null||bar==null||bar.getBackground()!=drawable||!bar.isShown())return event;
        bar.getLocationOnScreen(liquidTouchLocation);
        float x=event.getRawX(),y=event.getRawY();
        int action=event.getActionMasked();
        if(action==android.view.MotionEvent.ACTION_DOWN){
            liquidGestureGeneration++;
            liquidGestureBar=new WeakReference<>(bar);
            View tab=liquidTabAt(bar,x,y);
            liquidCandidate=tab!=null&&tab==getSelectedTabView();
            liquidDragging=false;liquidHoverTab.clear();
            liquidStartX=x;liquidStartY=y;liquidStartTime=event.getEventTime();
            if(liquidCandidate){
                tab.getLocationOnScreen(liquidTabLocation);
                liquidGrabOffset=liquidTabLocation[0]+tab.getWidth()/2f-x;
            }
            // V12.24: only the pressed tab reacts. Create, Search and Settings keep their own feedback.
            liquidHolding=tab!=null&&!liquidCandidate&&getSelectedTabView()!=null;
            if(liquidHolding){
                tab.getLocationOnScreen(liquidTabLocation);
                drawable.liquidHold(liquidTabLocation[0]+tab.getWidth()/2f-liquidTouchLocation[0]);
            }else drawable.liquidHold(Float.NaN);
            if(tab!=null)drawable.liquidTouchPosition(action,x-liquidTouchLocation[0]);
            return event;
        }
        if(liquidGestureBar.get()!=bar)return event;
        if(action==android.view.MotionEvent.ACTION_MOVE){
            float dx=Math.abs(x-liquidStartX),dy=Math.abs(y-liquidStartY);
            int slop=android.view.ViewConfiguration.get(bar.getContext()).getScaledTouchSlop();
            if(liquidHolding&&(dx>slop||dy>slop)){
                // No longer a tap: the pill goes back to the selected tab.
                liquidHolding=false;
                drawable.liquidTouchPosition(android.view.MotionEvent.ACTION_CANCEL,x-liquidTouchLocation[0]);
            }
            if(!liquidDragging&&liquidCandidate){
                if(longPressed||event.getEventTime()-liquidStartTime>=android.view.ViewConfiguration.getLongPressTimeout()
                        ||dy>slop&&dy>dx)liquidCandidate=false;
                else if(dx>slop&&dx>dy*1.2f)liquidDragging=true;
            }
            if(liquidDragging){
                drawable.liquidTouchPosition(action,x-liquidTouchLocation[0]+liquidGrabOffset);
                View hover=liquidTabAt(bar,x,y);
                if(hover!=liquidHoverTab.get()){
                    liquidHoverTab=new WeakReference<>(hover);
                    if(hover!=null&&Settings.LIQUID_GLASS_HAPTIC.get())
                        hover.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
                }
                return cancelLiquidTouch(event);
            }
            return event;
        }
        if(action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL
                ||action==android.view.MotionEvent.ACTION_POINTER_DOWN){
            boolean dragged=liquidDragging;
            View destination=dragged&&action==android.view.MotionEvent.ACTION_UP&&!longPressed
                    ?liquidTabAt(bar,x,y):null;
            // A long press opens something else and does not select the tab.
            if(longPressed)drawable.liquidHold(Float.NaN);
            drawable.liquidTouchPosition(action,x-liquidTouchLocation[0]);
            clearLiquidGesture(bar);
            if(dragged){
                if(destination!=null&&destination!=getSelectedTabView()){
                    final int generation=liquidGestureGeneration;
                    bar.post(()->{
                        if(generation!=liquidGestureGeneration||currentPivotBar.get()!=bar
                                ||!bar.isAttachedToWindow()||!destination.isShown()
                                ||!destination.isEnabled()||!belongsTo(destination,bar))return;
                        // Run a native tap after the original drag is cancelled. The synthetic
                        // pair must go through the bar itself, which owns its tab dispatch.
                        bar.getLocationOnScreen(liquidTouchLocation);
                        destination.getLocationOnScreen(liquidTabLocation);
                        float tx=liquidTabLocation[0]+destination.getWidth()/2f;
                        float ty=liquidTabLocation[1]+destination.getHeight()/2f;
                        long now=android.os.SystemClock.uptimeMillis();
                        android.view.MotionEvent down=android.view.MotionEvent.obtain(now,now,android.view.MotionEvent.ACTION_DOWN,tx,ty,0);
                        android.view.MotionEvent up=android.view.MotionEvent.obtain(now,now,android.view.MotionEvent.ACTION_UP,tx,ty,0);
                        // Dispatch expects bar-local coordinates; preserve screen-space raw
                        // coordinates for Morphe's own tab hit testing.
                        down.offsetLocation(-liquidTouchLocation[0],-liquidTouchLocation[1]);
                        up.offsetLocation(-liquidTouchLocation[0],-liquidTouchLocation[1]);
                        down.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
                        up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
                        liquidSynthetic=true;
                        try{bar.dispatchTouchEvent(down);bar.dispatchTouchEvent(up);}
                        catch(RuntimeException ex){Logger.printException(()->"Liquid Glass drag selection failure",ex);}
                        finally{liquidSynthetic=false;down.recycle();up.recycle();}
                    });
                }
                return cancelLiquidTouch(event);
            }
        }
        return event;
    }

    private YouTubeGlassNavigationBar() {"""),
    (YT, "Utils.isDarkModeEnabled() ? DARK_BLUR_TINT_ALPHA : LIGHT_BLUR_TINT_ALPHA, OPACITY_SCALE));", """liquidGlassActive() ? (Utils.isDarkModeEnabled() ? 0.18f : 0.24f)
                        : (Utils.isDarkModeEnabled() ? DARK_BLUR_TINT_ALPHA : LIGHT_BLUR_TINT_ALPHA), OPACITY_SCALE));"""),
    (YT, "return capsule.height() * CORNER_RADIUS_FRACTION;", """return capsule.height() * (liquidGlassActive() ? 0.5f : CORNER_RADIUS_FRACTION);"""),
    (GLASS, "                    appBackground.draw(canvas);", """                    if (!drawLiquidGlass(canvas, appBackground, radius)) {
                        appBackground.draw(canvas);
                    }"""),
    (GLASS, "                    host.drawBackdrop(canvas);", """                    if (!drawLiquidGlass(canvas, null, radius)) {
                        host.drawBackdrop(canvas);
                    }"""),
    (GLASS, "            host.getCapsule(getBounds(), capsule);", """            resetLiquidFrame();
            host.getCapsule(getBounds(), capsule);"""),
    (GLASS, """            if (Color.alpha(fillPaint.getColor()) != 0) {
                canvas.drawRoundRect(capsule, radius, radius, fillPaint);
            }
            canvas.drawRoundRect(capsule, radius, radius, sheenPaint);""", """            if (liquidGlassEnabled) {
                if (style == STYLE_DARK_PLAYER) drawLiquidPlayerGlass(canvas, radius);
                else drawLiquidTint(canvas, radius);
                drawLiquidPressGlow(canvas);
                drawLiquidOptics(canvas, capsule, radius, false);
            } else {
                if (Color.alpha(fillPaint.getColor()) != 0) {
                    canvas.drawRoundRect(capsule, radius, radius, fillPaint);
                }
                canvas.drawRoundRect(capsule, radius, radius, sheenPaint);
            }"""),
    # V12.23.1: the pressed selected tab already has the swelling pill; the app-side ripple in the
    # resting indicator shape showed as a second, smaller pill on top of it.
    (GLASS, """            radius = source.getButtonIndicator(button, indicator);
        }
""", """            radius = source.getButtonIndicator(button, indicator);
        }

        private GlassCapsuleDrawable liquidOwner;
        private boolean liquidTab;

        /** @param tab If a press on the button moves the pill to it. */
        public ButtonRipple liquidOwner(GlassCapsuleDrawable owner, boolean tab) {
            liquidOwner = owner;
            liquidTab = tab;
            return this;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (liquidOwner != null && liquidOwner.liquidOwnsPress(mask.button, liquidTab)) return;
            super.draw(canvas);
        }
"""),
    (GLASS, """    /**
     * Where the touch feedback of a button is drawn.
     */
""", """    /** V12.24: the liquid pill is the touch feedback of the tabs. Other buttons keep the ripple. */
    private boolean liquidOwnsPress(View button, boolean tab) {
        if (!liquidGlassEnabled || !liquidTouch) return false;
        View selected = host.getSelectedTabView();
        return selected != null && (tab || button == selected);
    }

    /**
     * Where the touch feedback of a button is drawn.
     */
"""),
    (YT, "button.setBackground(new GlassCapsuleDrawable.ButtonRipple(button, glass::getButtonIndicator, dark));",
     "button.setBackground(new GlassCapsuleDrawable.ButtonRipple(button, glass::getButtonIndicator, dark).liquidOwner(glass, liquidIsTab(button)));"),
    (GLASS, "            if (rimScale <= 0) return;", """            if (liquidGlassEnabled || rimScale <= 0) return;"""),
    (GLASS, "        canvas.drawRoundRect(scratch, radius, radius, indicatorPaint);", """        if (liquidGlassEnabled) {
            liquidSelectedBounds.set(scratch);
            if(liquidTouch){
                float density=view.getResources().getDisplayMetrics().density;
                float desired=liquidTracking?liquidDragCenter
                        :Float.isNaN(liquidHoldCenter)?scratch.centerX():liquidHoldCenter;
                float half=scratch.width()/2f;
                desired=Math.max(capsule.left+INDICATOR_INSET+half,
                        Math.min(capsule.right-INDICATOR_INSET-half,desired));
                boolean animate=view.isAttachedToWindow()&&view.isShown()
                        && !liquidPowerSaving()
                        && (android.os.Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled());
                long motionNow=android.os.SystemClock.uptimeMillis();
                liquidMotion.step(motionNow,desired,scratch.width(),density,animate);
                liquidPress=liquidMotion.pressValue();
                float stretch=liquidMotion.stretch();
                // V12.13: YTXTube/LiquidBottomTabs-style press: the held pill swells more.
                float width=liquidMotion.width()*(1f+0.28f*liquidPress+0.18f*stretch);
                float height=scratch.height()*(1f+0.14f*liquidPress-0.05f*stretch);
                float center=Math.max(capsule.left+width/2f,
                        Math.min(capsule.right-width/2f,liquidMotion.center()));
                liquidSelectedBounds.set(center-width/2f,scratch.centerY()-height/2f,
                        center+width/2f,scratch.centerY()+height/2f);
                liquidUpdateMotionMode(motionNow,animate);
            } else {liquidMotionFast=false;liquidCancelRestore();}
            float progress=Math.max(liquidProgress(),liquidMotion.stretch()*0.65f);
            if (!liquidSelectedBounds.intersect(capsule.left + INDICATOR_INSET * 0.5f,
                    capsule.top + INDICATOR_INSET * 0.5f,
                    capsule.right - INDICATOR_INSET * 0.5f,
                    capsule.bottom - INDICATOR_INSET * 0.5f)) return;
            float lensRadius = Math.min(liquidSelectedBounds.width(),liquidSelectedBounds.height())/2f;
            int clip = canvas.save();
            try {
                canvas.clipPath(capsulePath);
                boolean refracted = !liquidMotionFast && drawLiquidSelection(canvas, liquidSelectedBounds, lensRadius, progress);
                liquidOpticsPaint.setShader(null);
                liquidOpticsPaint.setStyle(Paint.Style.FILL);
                liquidOpticsPaint.setColor(liquidDark() ? Color.WHITE : Color.BLACK);
                // V12.23: dark theme: one flat 19% white film, at rest and in motion (measured from the reference).
                liquidOpticsPaint.setAlpha(Math.round(liquidDark() && style != STYLE_DARK_PLAYER ? 48f+10f*progress : liquidMotionFast ? (liquidDark()? 27f:19f)+8f*progress : (refracted ? 20 : 35)*(1f-progress)+(refracted ? 6 : 12)*progress));
                canvas.drawRoundRect(liquidSelectedBounds,lensRadius,lensRadius,liquidOpticsPaint);
                drawLiquidOptics(canvas,liquidSelectedBounds,lensRadius,true);
            } finally {
                canvas.restoreToCount(clip);
            }
        } else {
            canvas.drawRoundRect(scratch, radius, radius, indicatorPaint);
        }"""),
]
ADDITIONS = {
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassPlayer.java": "LiquidGlassPlayer.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassVideo.java": "LiquidGlassVideo.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/overlay/LiquidGlassPlayerPatch.kt": "LiquidGlassPlayerPatch.kt",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassButtons.java": "LiquidGlassButtons.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/LiquidGlassButtonsPatch.kt": "LiquidGlassButtonsPatch.kt",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuStyle.java": "LiquidGlassMenuStyle.java",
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
