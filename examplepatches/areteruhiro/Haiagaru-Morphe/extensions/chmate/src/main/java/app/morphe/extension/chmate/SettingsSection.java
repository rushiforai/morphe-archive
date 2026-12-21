package app.morphe.extension.chmate;

import android.widget.LinearLayout;
import java.util.function.BooleanSupplier;

/** Presentation only. The child controls retain their original preference writers. */
public final class SettingsSection extends LinearLayout {
    public static final int KEYWORDS_TAG = 0x7e0b0022;
    public static final int CATALOG_ONLY_TAG = 0x7e0b0023;
    public static final int SEARCH_FORM_TAG = 0x7e0b0024;
    public static final int SEARCH_OPEN_TAG = 0x7e0b0025;
    public static final class SearchForm {
        private final java.util.function.Supplier<android.view.ViewGroup> model;
        public final java.util.function.Consumer<String> open;
        private android.view.ViewGroup cached;
        private SearchForm(java.util.function.Supplier<android.view.ViewGroup> model,
                           java.util.function.Consumer<String> open) {
            this.model = model;
            this.open = open;
        }
        public android.view.ViewGroup model() {
            if (cached == null) cached = model.get();
            return cached;
        }
    }

    static void searchForm(android.view.View button,
                           java.util.function.Supplier<android.view.ViewGroup> model,
                           java.util.function.Consumer<String> open) {
        button.setTag(SEARCH_FORM_TAG, new SearchForm(model, open));
    }

    static android.widget.LinearLayout searchLabels(android.content.Context context, String... labels) {
        android.widget.LinearLayout model = new android.widget.LinearLayout(context);
        for (String label : labels) {
            android.widget.Button row = new android.widget.Button(context);
            row.setText(label);
            model.addView(row);
        }
        return model;
    }
    public final String title, summary;
    public final boolean collapsed;
    public BooleanSupplier available = () -> true;
    public String unavailableMessage = "";

    private SettingsSection(LinearLayout root, String title, String summary, boolean collapsed) {
        super(root.getContext());
        this.title=title;this.summary=summary;this.collapsed=collapsed;
        setOrientation(VERTICAL);root.addView(this);
    }

    public static SettingsSection add(LinearLayout root, String title, String summary, boolean collapsed) {
        return new SettingsSection(root,title,summary,collapsed);
    }
}
