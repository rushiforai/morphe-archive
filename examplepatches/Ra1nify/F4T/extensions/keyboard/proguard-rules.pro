# R8 rules for the keyboard extension.
#
# The extension is not referenced from inside its own module: the patched host calls its entry
# points through injected invoke-statics, so R8 sees no usage and would strip everything without
# these rules. The entry points are also called by descriptor from the patches, so keep the exact
# class and method names.

-keep class app.ra1nify.f4t.extension.keyboard.** { *; }

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.KeyboardEntry {
    public static void onAppCreate(android.app.Application);
    public static boolean isBypassAllLimitsEnabled();
    public static boolean shouldBypassDayNight();
    public static boolean isLiquidGlassEnabled();
    public static java.lang.Float liquidKeyAlpha();
    public static int scaleKeyAlpha255(int);
    public static int effectiveBlurRadius(int);
    public static float effectiveCornerTopLeft(float, float, float, float);
    public static float effectiveCornerTopRight(float, float, float, float);
    public static float effectiveEdgeCornerTopLeft(java.lang.Object, float, float, float, float);
    public static float effectiveEdgeCornerTopRight(java.lang.Object, float, float, float, float);
    public static void applyMaterialParams(java.lang.Object);
    public static void captureBlurTarget(java.lang.Object);
    public static void captureCornerTarget(java.lang.Object, float, float, float, float);
    public static void captureEdgeTarget(java.lang.Object, float, float, float, float);
    public static void reapplyLive();
    public static void configureBlurFactory(java.lang.String);
    public static void configureDayNightClass(java.lang.String);
    public static void triggerLiveRefresh();
    public static void onKeyRendererDraw(java.lang.Object);
}

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.KeyboardTouch {
    public static void onKeyboardTouch(android.view.View, android.view.MotionEvent);
    public static void beginKeyDraw(android.graphics.Canvas, java.lang.Object, android.view.View);
    public static void endKeyDraw(android.graphics.Canvas);
    public static boolean shouldSkipBake(java.lang.Object);
    public static java.util.List beginShadowPass(android.graphics.Canvas, java.util.List, boolean, boolean);
    public static void endShadowPass(android.graphics.Canvas, boolean, int, java.lang.String, java.lang.String);
    public static void endDrawFrame();
}

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.PerKeyBounds {
    public static void configure(java.lang.String);
}

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.AiWriterRelay {
    public static void configure(java.lang.String);
    public static void launch(android.content.Context, android.content.Intent);
    public static void onRelayCreate(android.app.Activity);
    public static void onRelayResult(android.app.Activity, int, int, android.content.Intent);
}

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.AutofillButton {
    public static java.lang.Object[] prepareTransform(java.lang.Object, java.lang.Object, java.lang.String);
    public static java.lang.Object fixCatalog(java.lang.Object, java.lang.Object, java.lang.String);
    public static java.lang.Object transformToolbox(java.lang.Object, java.lang.Object);
    public static void transformToolboxInPlace(java.lang.Object, java.lang.Object);
    public static java.lang.Object prepareLayoutList(java.lang.Object, java.lang.Object, java.lang.String);
    public static void bindToolbarClicks(java.lang.Object);
    public static android.graphics.drawable.Drawable iconForItem(java.lang.Object);
    public static android.graphics.drawable.Drawable themeIcon(java.lang.Object, java.lang.Object);
    public static void captureIme(java.lang.Object);
}

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.FootPrintPicker {
    public static void onActivityResult(java.lang.Object, int, int, android.content.Intent);
}

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.AutofillStrip {
    public static android.view.inputmethod.InlineSuggestionsRequest createRequest(java.lang.Object, android.os.Bundle, java.lang.String);
    public static void onResponse(java.lang.Object, java.lang.Object, java.lang.String);
    public static void onReset(java.lang.Object);
}

-keepclassmembers class app.ra1nify.f4t.extension.keyboard.SettingsEntry {
    public static void afterCreatePreferences(java.lang.Object);
    public static void beforeDocumentCreate(java.lang.Object);
    public static void captureDocumentActivity(java.lang.Object);
    public static void afterDocumentCreate();
}
