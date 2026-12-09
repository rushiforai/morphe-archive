package org.ungoogled.car;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.constraints.ConstraintManager;
import androidx.car.app.model.Action;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.Row;
import androidx.car.app.model.SearchTemplate;
import androidx.car.app.model.Template;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import java.util.Collections;
import java.util.List;

/**
 * Android Auto's keyboard and autocomplete rows for the search field in Maps' projected UI.
 */
final class MapsSearchScreen extends Screen {
    private static final String TAG = "UA-CAR";
    /** More than any search box holds. */
    private static final int ALL = 10_000;

    private final InputConnection field;
    private final EditorInfo info;
    private final ProjectionHost maps;
    private final String initial;
    private final int resultLimit;
    private final Handler main = new Handler(Looper.getMainLooper());
    private String query;
    private List<MapsViews.SearchResult> results = Collections.emptyList();
    private List<MapsViews.SearchResult> previousQueryResults = Collections.emptyList();
    private final Runnable watchResults = new Runnable() {
        @Override public void run() {
            refreshResults();
            main.postDelayed(this, 200);
        }
    };

    MapsSearchScreen(@NonNull CarContext context, InputConnection field, EditorInfo info,
                     ProjectionHost maps, Runnable onClosed) {
        super(context);
        this.field = field;
        this.info = info;
        this.maps = maps;
        initial = query = text();
        resultLimit = context.getCarService(ConstraintManager.class)
                .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST);
        getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override public void onStart(@NonNull LifecycleOwner owner) {
                main.post(watchResults);
            }

            @Override public void onStop(@NonNull LifecycleOwner owner) {
                main.removeCallbacks(watchResults);
            }

            @Override public void onDestroy(@NonNull LifecycleOwner owner) {
                onClosed.run();
            }
        });
    }

    private void refreshResults() {
        List<MapsViews.SearchResult> current = maps.searchResults(resultLimit);
        if (sameResults(current, previousQueryResults)) current = Collections.emptyList();
        else previousQueryResults = Collections.emptyList();
        if (sameResults(results, current)) return;
        results = current;
        invalidate();
    }

    private static boolean sameResults(List<MapsViews.SearchResult> a, List<MapsViews.SearchResult> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (a.get(i).view != b.get(i).view || !a.get(i).labels.equals(b.get(i).labels)) return false;
        }
        return true;
    }

    private void select(MapsViews.SearchResult result) {
        if (!results.contains(result)) return;
        for (MapsViews.SearchResult current : maps.searchResults(resultLimit)) {
            if (current.view == result.view && current.labels.equals(result.labels) && current.view.performClick()) {
                finish();
                return;
            }
        }
        refreshResults();
    }

    private String text() {
        try {
            CharSequence before = field.getTextBeforeCursor(ALL, 0);
            CharSequence selected = field.getSelectedText(0);
            CharSequence after = field.getTextAfterCursor(ALL, 0);
            return (before == null ? "" : before.toString()) + (selected == null ? "" : selected.toString())
                    + (after == null ? "" : after.toString());
        } catch (RuntimeException e) {
            return "";
        }
    }

    /** Replaces the whole text of Maps' field. */
    private void setText(String text) {
        if (query.equals(text)) return;
        previousQueryResults = maps.searchResults(resultLimit);
        query = text;
        if (!results.isEmpty()) {
            results = Collections.emptyList();
            invalidate();
        }
        try {
            field.beginBatchEdit();
            try {
                CharSequence before = field.getTextBeforeCursor(ALL, 0);
                CharSequence after = field.getTextAfterCursor(ALL, 0);
                field.finishComposingText();
                field.deleteSurroundingText(before == null ? 0 : before.length(), after == null ? 0 : after.length());
                field.commitText(text, 1);
            } finally {
                field.endBatchEdit();
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "writing into Maps' text field", e);
        }
    }

    private int action() {
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        return action == EditorInfo.IME_ACTION_NONE || action == EditorInfo.IME_ACTION_UNSPECIFIED
                ? EditorInfo.IME_ACTION_SEARCH : action;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        SearchTemplate.Builder builder = new SearchTemplate.Builder(new SearchTemplate.SearchCallback() {
            @Override
            public void onSearchTextChanged(@NonNull String searchText) {
                setText(searchText);
            }

            @Override
            public void onSearchSubmitted(@NonNull String searchText) {
                setText(searchText);
                try {
                    field.performEditorAction(action());
                } catch (RuntimeException e) {
                    Log.w(TAG, "running the action of Maps' text field", e);
                }
                finish();
            }
        })
                .setHeaderAction(Action.BACK)
                .setShowKeyboardByDefault(true);
        if (!TextUtils.isEmpty(initial)) builder.setInitialSearchText(initial);
        if (!TextUtils.isEmpty(info.hintText)) builder.setSearchHint(info.hintText.toString());
        ItemList.Builder items = new ItemList.Builder();
        for (MapsViews.SearchResult result : results) {
            Row.Builder row = new Row.Builder().setTitle(result.labels.get(0)).setOnClickListener(() -> select(result));
            for (int i = 1; i < result.labels.size(); i++) row.addText(result.labels.get(i));
            items.addItem(row.build());
        }
        builder.setItemList(items.build());
        return builder.build();
    }
}
