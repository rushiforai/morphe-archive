package app.vibegram.extension.settings;

import android.content.Context;

/**
 * Declarative descriptor for a single row inside the VibeGram Settings screen.
 * Rendered using Telegram's native UItem (Lh3c) cells so layout and theme stay 100% native.
 */
public final class VibeGramSettingItem {
    public enum Type {
        TOGGLE,
        ACTION,
        INFO
    }

    public interface ValueProvider {
        CharSequence getValue(Context context);
    }

    public interface VisibilityProvider {
        boolean isVisible(Context context);
    }

    public interface OnToggleListener {
        void onToggle(Context context, boolean newValue);
    }

    public interface OnActionClickListener {
        void onClick(Context context, Runnable refreshList);
    }

    private final Type type;
    private final String key;
    private final VibeGramStrings.TextProvider titleProvider;
    private final boolean defaultBoolean;
    private final ValueProvider valueProvider;
    private final VisibilityProvider visibilityProvider;
    private final OnToggleListener toggleListener;
    private final OnActionClickListener actionClickListener;

    private VibeGramSettingItem(
            Type type,
            String key,
            VibeGramStrings.TextProvider titleProvider,
            boolean defaultBoolean,
            ValueProvider valueProvider,
            VisibilityProvider visibilityProvider,
            OnToggleListener toggleListener,
            OnActionClickListener actionClickListener
    ) {
        this.type = type;
        this.key = key;
        this.titleProvider = titleProvider;
        this.defaultBoolean = defaultBoolean;
        this.valueProvider = valueProvider;
        this.visibilityProvider = visibilityProvider;
        this.toggleListener = toggleListener;
        this.actionClickListener = actionClickListener;
    }

    public static VibeGramSettingItem toggle(
            String key,
            String title,
            boolean defaultValue,
            OnToggleListener listener
    ) {
        return toggle(key, VibeGramStrings.literal(title), defaultValue, listener);
    }

    public static VibeGramSettingItem toggle(
            String key,
            VibeGramStrings.TextProvider titleProvider,
            boolean defaultValue,
            OnToggleListener listener
    ) {
        return new VibeGramSettingItem(
                Type.TOGGLE,
                key,
                titleProvider,
                defaultValue,
                null,
                null,
                listener,
                null
        );
    }

    public static VibeGramSettingItem action(
            String key,
            String title,
            ValueProvider valueProvider,
            OnActionClickListener clickListener
    ) {
        return action(key, VibeGramStrings.literal(title), valueProvider, null, clickListener);
    }

    public static VibeGramSettingItem action(
            String key,
            VibeGramStrings.TextProvider titleProvider,
            ValueProvider valueProvider,
            OnActionClickListener clickListener
    ) {
        return action(key, titleProvider, valueProvider, null, clickListener);
    }

    public static VibeGramSettingItem action(
            String key,
            VibeGramStrings.TextProvider titleProvider,
            ValueProvider valueProvider,
            VisibilityProvider visibilityProvider,
            OnActionClickListener clickListener
    ) {
        return new VibeGramSettingItem(
                Type.ACTION,
                key,
                titleProvider,
                false,
                valueProvider,
                visibilityProvider,
                null,
                clickListener
        );
    }

    public static VibeGramSettingItem info(String key, String title, final String value) {
        return info(key, VibeGramStrings.literal(title), value);
    }

    public static VibeGramSettingItem info(
            String key,
            VibeGramStrings.TextProvider titleProvider,
            final String value
    ) {
        return info(key, titleProvider, new ValueProvider() {
            @Override
            public CharSequence getValue(Context context) {
                return value;
            }
        });
    }

    public static VibeGramSettingItem info(
            String key,
            String title,
            ValueProvider valueProvider
    ) {
        return info(key, VibeGramStrings.literal(title), valueProvider);
    }

    public static VibeGramSettingItem info(
            String key,
            VibeGramStrings.TextProvider titleProvider,
            ValueProvider valueProvider
    ) {
        return new VibeGramSettingItem(
                Type.INFO,
                key,
                titleProvider,
                false,
                valueProvider,
                null,
                null,
                null
        );
    }

    public Type getType() {
        return type;
    }

    public String getKey() {
        return key;
    }

    public String getTitle() {
        return titleProvider != null ? titleProvider.getText() : "";
    }

    public boolean getDefaultBoolean() {
        return defaultBoolean;
    }

    public boolean isVisible(Context context) {
        return visibilityProvider == null || visibilityProvider.isVisible(context);
    }

    public CharSequence getValue(Context context) {
        return valueProvider != null ? valueProvider.getValue(context) : null;
    }

    public OnToggleListener getToggleListener() {
        return toggleListener;
    }

    public OnActionClickListener getActionClickListener() {
        return actionClickListener;
    }
}
