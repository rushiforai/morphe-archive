package app.morphe.extension.mfp.patches;

import android.database.DataSetObserver;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.HeaderViewListAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.mfp.settings.preference.GoalDatePreference;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Goals screen: an optional "Goal Weight Date" row after the Goal Weight row. The date is
 * saved on the device, as the app has no goal date.
 */
@SuppressWarnings("unused")
public final class GoalWeightDatePatch {
    private GoalWeightDatePatch() {
    }

    /** Injection point. Called with the Goals screen's view when it is created. */
    public static void onGoalsViewCreated(View root) {
        try {
            ListView list = find(root);
            if (list == null) return;
            list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (!list.isAttachedToWindow()) return true;
                    try {
                        ListAdapter adapter = list.getAdapter();
                        // The list has a footer, so the adapter is wrapped by the list.
                        if (adapter instanceof HeaderViewListAdapter) adapter = ((HeaderViewListAdapter) adapter).getWrappedAdapter();
                        if (adapter != null && !(adapter instanceof Wrapper)) {
                            wrap(list, adapter);
                            return false;
                        }
                    } catch (Exception ex) {
                        list.getViewTreeObserver().removeOnPreDrawListener(this);
                        Logger.printException(() -> "GoalWeightDatePatch failure", ex);
                    }
                    return true;
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onGoalsViewCreated failure", ex);
        }
    }

    private static ListView find(View view) {
        if (view instanceof ListView) return (ListView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ListView found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void wrap(ListView list, ListAdapter adapter) {
        Wrapper wrapper = new Wrapper(list, adapter);
        AdapterView.OnItemClickListener original = list.getOnItemClickListener();
        list.setAdapter(wrapper);
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (wrapper.isDateRow(position)) {
                GoalDatePreference.pick(list.getContext(), wrapper::notifyDataSetChanged);
            } else if (original != null) {
                original.onItemClick(parent, view, position, id);
            }
        });
    }

    private static final class Wrapper extends BaseAdapter {
        private final ListView list;
        private final ListAdapter delegate;
        /** Index of the Goal Weight row in the app's list, or -1. */
        private int goalIndex = -1;
        private boolean searched;

        Wrapper(ListView list, ListAdapter delegate) {
            this.list = list;
            this.delegate = delegate;
            delegate.registerDataSetObserver(new DataSetObserver() {
                @Override
                public void onChanged() {
                    searched = false;
                    notifyDataSetChanged();
                }

                @Override
                public void onInvalidated() {
                    searched = false;
                    notifyDataSetInvalidated();
                }
            });
        }

        /** The Goal Weight row: its view has the text of the app's goal weight string. */
        private int goalIndex() {
            if (searched) return goalIndex;
            searched = true;
            goalIndex = -1;
            int id = ResourceUtils.getStringIdentifier("goal_weight");
            if (id == 0 || delegate.getCount() == 0) return -1;
            String title = list.getContext().getString(id);
            for (int i = 0; i < delegate.getCount(); i++) {
                View view = delegate.getView(i, null, list);
                if (view != null && texts(view).stream().anyMatch(t -> title.equalsIgnoreCase(String.valueOf(t.getText())))) {
                    goalIndex = i;
                    break;
                }
            }
            return goalIndex;
        }

        boolean isDateRow(int position) {
            int goal = goalIndex();
            return goal >= 0 && position == goal + 1;
        }

        /** The position in the app's list, for a position in this one. */
        private int source(int position) {
            int goal = goalIndex();
            return goal >= 0 && position > goal + 1 ? position - 1 : position;
        }

        @Override
        public int getCount() {
            return delegate.getCount() + (goalIndex() >= 0 ? 1 : 0);
        }

        @Override
        public Object getItem(int position) {
            return delegate.getItem(isDateRow(position) ? goalIndex() : source(position));
        }

        @Override
        public long getItemId(int position) {
            return isDateRow(position) ? -1 : delegate.getItemId(source(position));
        }

        @Override
        public boolean hasStableIds() {
            return false;
        }

        @Override
        public int getViewTypeCount() {
            return delegate.getViewTypeCount();
        }

        @Override
        public int getItemViewType(int position) {
            return delegate.getItemViewType(isDateRow(position) ? goalIndex() : source(position));
        }

        @Override
        public boolean areAllItemsEnabled() {
            return delegate.areAllItemsEnabled();
        }

        @Override
        public boolean isEnabled(int position) {
            return isDateRow(position) || delegate.isEnabled(source(position));
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (!isDateRow(position)) return delegate.getView(source(position), convertView, parent);
            // The Goal Weight row's layout, with the goal date's texts.
            View view = delegate.getView(goalIndex(), convertView, parent);
            List<TextView> texts = texts(view);
            if (texts.size() >= 2) {
                texts.get(0).setText("Goal Weight Date");
                LocalDate date = GoalDate.goalDate();
                String text = date == null ? "Not set"
                        : date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
                // The goal weight's text is the first other text shown; clear any others.
                boolean first = true;
                for (int i = 1; i < texts.size(); i++) {
                    TextView t = texts.get(i);
                    if (t.getVisibility() != View.VISIBLE || t.getText().length() == 0) continue;
                    t.setText(first ? text : "");
                    first = false;
                }
                if (first) texts.get(texts.size() - 1).setText(text);
            }
            return view;
        }
    }

    private static List<TextView> texts(View view) {
        List<TextView> result = new ArrayList<>();
        collect(view, result);
        return result;
    }

    private static void collect(View view, List<TextView> result) {
        if (view instanceof TextView) {
            result.add((TextView) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), result);
        }
    }
}
