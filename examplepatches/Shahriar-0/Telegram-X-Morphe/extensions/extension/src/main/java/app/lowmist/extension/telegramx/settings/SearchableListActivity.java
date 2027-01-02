package app.lowmist.extension.telegramx.settings;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.ui.Dim;

/**
 * A screen with a list of chats or people, and a field to search them.
 */
public abstract class SearchableListActivity extends BaseSettingsActivity {

    protected static final class Row {
        public final long id;
        public final String title;
        public final String summary;
        /**
         * Rows that the user changed are bold and come first.
         */
        public final boolean isChanged;

        public Row(long id, String title, String summary, boolean isChanged) {
            this.id = id;
            this.title = title;
            this.summary = summary;
            this.isChanged = isChanged;
        }
    }

    private final RowAdapter adapter = new RowAdapter();
    private List<Row> rows = Collections.emptyList();
    private EditText search;

    /**
     * @param titleName  The name of the string that is the title of the screen.
     * @param searchName The name of the string that is shown in the empty search field.
     * @param emptyName  The name of the string that is shown if there is nothing in the list.
     */
    protected final void createList(String titleName, String searchName, String emptyName) {
        setTitle(ResourceUtils.getString(titleName));

        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint(ResourceUtils.getString(searchName));
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                updateList();
            }
        });

        TextView empty = new TextView(this);
        empty.setText(ResourceUtils.getString(emptyName));
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(Dim.dp(24), Dim.dp(24), Dim.dp(24), Dim.dp(24));

        ListView list = new ListView(this);
        list.setAdapter(adapter);
        list.setEmptyView(empty);
        list.setOnItemClickListener((parent, view, position, id) -> {
            try {
                onRowClicked(rows.get(position));
            } catch (Exception ex) {
                Logger.printException(() -> "onRowClicked failure", ex);
            }
        });

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams searchLayout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLayout.setMargins(Dim.dp(16), Dim.dp(8), Dim.dp(16), 0);
        layout.addView(search, searchLayout);
        layout.addView(empty);
        layout.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(layout);

        updateList();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            createList();
        } catch (Exception ex) {
            Logger.printException(() -> "onCreate failure", ex);
        }
    }

    /**
     * Calls {@link #createList(String, String, String)}.
     */
    protected abstract void createList();

    /**
     * @param query In lower case, and empty if the user does not search.
     */
    protected abstract List<Row> getRows(String query);

    protected abstract void onRowClicked(Row row);

    protected final void updateList() {
        rows = getRows(search.getText().toString().trim().toLowerCase(Locale.ROOT));
        adapter.notifyDataSetChanged();
    }

    /**
     * Sorts by name, with the rows that the user changed first.
     */
    protected static void sort(List<Row> rows) {
        Collections.sort(rows, (first, second) -> first.isChanged == second.isChanged
                ? first.title.compareToIgnoreCase(second.title)
                : first.isChanged ? -1 : 1);
    }

    protected static boolean contains(@Nullable String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }

    private final class RowAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return rows.size();
        }

        @Override
        public Row getItem(int position) {
            return rows.get(position);
        }

        @Override
        public long getItemId(int position) {
            return getItem(position).id;
        }

        @Override
        public View getView(int position, @Nullable View oldView, ViewGroup parent) {
            LinearLayout view = oldView instanceof LinearLayout layout ? layout : createView();
            TextView title = (TextView) view.getChildAt(0);
            TextView summary = (TextView) view.getChildAt(1);

            Row row = getItem(position);
            title.setText(row.title);
            title.setTypeface(null, row.isChanged ? Typeface.BOLD : Typeface.NORMAL);
            summary.setText(row.summary);
            return view;
        }

        private LinearLayout createView() {
            LinearLayout view = new LinearLayout(SearchableListActivity.this);
            view.setOrientation(LinearLayout.VERTICAL);
            view.setPadding(Dim.dp(20), Dim.dp(12), Dim.dp(20), Dim.dp(12));
            view.addView(createText(16, 1f));
            view.addView(createText(13, 0.7f));
            return view;
        }

        private TextView createText(int size, float alpha) {
            TextView view = new TextView(SearchableListActivity.this);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
            view.setAlpha(alpha);
            view.setSingleLine(true);
            view.setEllipsize(TextUtils.TruncateAt.END);
            return view;
        }
    }
}
