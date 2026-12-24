package xyz.urro.gboard;

/** Names resolved from the input APK by the patch, never from its version number. */
final class NativeApi {
    private NativeApi() {}
    private static String missing(String name) { throw new IllegalStateException("Gboard API not resolved: " + name); }

    // Settings
    static String preferenceKey() { return missing("preferenceKey"); }
    static String preferenceContext() { return missing("preferenceContext"); }
    static String preferenceSummary() { return missing("preferenceSummary"); }
    static String preferenceSummarySetter() { return missing("preferenceSummarySetter"); }

    // Clipboard
    static String itemClass() { return missing("itemClass"); }
    static String builderClass() { return missing("builderClass"); }
    static String itemType() { return missing("itemType"); }
    static String itemText() { return missing("itemText"); }
    static String itemUri() { return missing("itemUri"); }
    static String itemPinned() { return missing("itemPinned"); }
    static String builderId() { return missing("builderId"); }
    static String builderTime() { return missing("builderTime"); }
    static String builderText() { return missing("builderText"); }
    static String builderUri() { return missing("builderUri"); }
    static String adapterContext() { return missing("adapterContext"); }
    static String adapterItems() { return missing("adapterItems"); }
    static String adapterBitmaps() { return missing("adapterBitmaps"); }
    static String adapterRecycler() { return missing("adapterRecycler"); }
    static String adapterKeyboard() { return missing("adapterKeyboard"); }
    static String recyclerLayout() { return missing("recyclerLayout"); }
    static String stickyTitle() { return missing("stickyTitle"); }
    static String holderView() { return missing("holderView"); }
    static String cardCheckbox() { return missing("cardCheckbox"); }
    static String headerTitle() { return missing("headerTitle"); }
    static String headerEdit() { return missing("headerEdit"); }
    static String headerVisibility() { return missing("headerVisibility"); }
    static String popupItem() { return missing("popupItem"); }
    static String paste() { return missing("paste"); }
    static String refresh() { return missing("refresh"); }
    static String header() { return missing("header"); }
    static String holderPosition() { return missing("holderPosition"); }
    static String visiblePositions() { return missing("visiblePositions"); }

    // Translate
    static String editorFocus() { return missing("editorFocus"); }
    static String translateQueryView() { return missing("translateQueryView"); }
    static String translateUi() { return missing("translateUi"); }
    static String translateConsumer() { return missing("translateConsumer"); }
    static String translateTouch() { return missing("translateTouch"); }
    static String editorConsumer() { return missing("editorConsumer"); }
    static String uiRoot() { return missing("uiRoot"); }
    static String uiOptions() { return missing("uiOptions"); }
    static String uiQueryBackground() { return missing("uiQueryBackground"); }
    static String uiLanguageBar() { return missing("uiLanguageBar"); }
    static String uiQueryView() { return missing("uiQueryView"); }
    static String controllerClass() { return missing("controllerClass"); }
    static String controllerLanguages() { return missing("controllerLanguages"); }
    static String controllerQuery() { return missing("controllerQuery"); }
    static String controllerApply() { return missing("controllerApply"); }
    static String controllerReconnect() { return missing("controllerReconnect"); }
    static String sourceLanguage() { return missing("sourceLanguage"); }
    static String targetLanguage() { return missing("targetLanguage"); }
    static String selectedLanguage() { return missing("selectedLanguage"); }
    static String availableLanguages() { return missing("availableLanguages"); }
    static String selectLanguage() { return missing("selectLanguage"); }
}
