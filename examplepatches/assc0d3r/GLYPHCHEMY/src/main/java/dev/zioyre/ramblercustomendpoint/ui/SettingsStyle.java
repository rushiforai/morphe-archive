package dev.zioyre.ramblercustomendpoint.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import dev.zioyre.ramblercustomendpoint.R;

/**
 * Custom preference style for Rambler Custom Endpoint settings - v1.1.0 addition.
 * Provides consistent UI styling for endpoint configuration preferences.
 */
public final class SettingsStyle {
    private SettingsStyle() {}

    public static void applyEndpointStyle(@NonNull Preference preference, @Nullable String summary) {
        preference.setIconSpaceReserved(false);
        if (summary != null) {
            preference.setSummary(summary);
        }
    }

    public static @NonNull View createEndpointView(@NonNull Context context,
                                                    @NonNull ViewGroup parent,
                                                    @NonNull String label,
                                                    @Nullable String value) {
        View view = LayoutInflater.from(context).inflate(
            R.layout.rambler_preference_endpoint, parent, false);
        TextView labelView = view.findViewById(R.id.endpoint_label);
        TextView valueView = view.findViewById(R.id.endpoint_value);
        labelView.setText(label);
        if (value != null) {
            valueView.setText(value);
        }
        return view;
    }

    public static class EndpointAdapter extends BaseAdapter {
        private final Context mContext;
        private final String[] mLabels;
        private final String[] mValues;

        public EndpointAdapter(@NonNull Context context,
                               @NonNull String[] labels,
                               @NonNull String[] values) {
            mContext = context;
            mLabels = labels;
            mValues = values;
        }

        @Override
        public int getCount() {
            return mLabels.length;
        }

        @Override
        public Object getItem(int position) {
            return mLabels[position];
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public @NonNull View getView(int position, @Nullable View convertView,
                                     @NonNull ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = LayoutInflater.from(mContext).inflate(
                    R.layout.rambler_preference_endpoint_item, parent, false);
            }
            TextView label = view.findViewById(R.id.item_label);
            TextView value = view.findViewById(R.id.item_value);
            label.setText(mLabels[position]);
            value.setText(mValues[position]);
            return view;
        }
    }

    public static void bindPreferenceViewHolder(@NonNull PreferenceViewHolder holder,
                                                 @NonNull String label,
                                                 @Nullable String value) {
        TextView labelView = holder.findViewById(android.R.id.title);
        TextView valueView = holder.findViewById(android.R.id.summary);
        if (labelView != null) labelView.setText(label);
        if (valueView != null && value != null) valueView.setText(value);
    }
}