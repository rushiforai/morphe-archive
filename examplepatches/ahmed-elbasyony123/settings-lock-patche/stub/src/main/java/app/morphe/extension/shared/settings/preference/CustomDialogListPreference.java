package app.morphe.extension.shared.settings.preference;

import android.app.Dialog;
import android.content.Context;
import android.preference.ListPreference;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import java.util.function.IntConsumer;

import app.morphe.extension.shared.settings.Setting;

@SuppressWarnings("deprecation")
public class CustomDialogListPreference extends ListPreference implements SettingPreference {
    public CustomDialogListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public CustomDialogListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public CustomDialogListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomDialogListPreference(Context context) {
        super(context);
    }

    public CustomDialogListPreference(Context context, Setting<?> setting) {
        super(context);
    }

    protected CharSequence[] getEntriesForDialog() {
        return getEntries();
    }

    protected void clearHighlightedEntriesForDialog() {
    }

    public static Dialog createListDialog(Context context,
                                          String title,
                                          CharSequence[] entries,
                                          CharSequence[] entryValues,
                                          @Nullable String selectedValue,
                                          IntConsumer onSelected) {
        return null;
    }

    @Override
    protected boolean persistString(String value) {
        return false;
    }

    @Override
    public void updateFromSetting() {
    }
}
