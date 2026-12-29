import android.content.Context;
import android.content.res.Resources;
import android.util.SparseArray;
import android.view.View;
import app.vibegram.extension.settings.VibeGramSettingsCategory;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramStrings;
import java.util.ArrayList;
import java.util.List;
import org.telegram.ui.ActionBar.e;

/**
 * Level-1 root screen "Настройки VibeGram" extending Telegram's UniversalFragment (Ls4c).
 *
 * Displays Telegram-style category rows (Ld7a.i with squircle icon, title, and live subtitle)
 * rather than a flat list of switches. Clicking a category pushes its dedicated group screen
 * onto Telegram's native fragment stack via presentFragment(...).
 */
public final class VibeGramSettingsScreen extends s4c {
    private static final int CATEGORY_ID_BASE = 1000;

    private final SparseArray<VibeGramSettingsCategory> renderedCategories =
            new SparseArray<VibeGramSettingsCategory>();
    private Context screenContext;

    public VibeGramSettingsScreen() {
        super();
    }

    @Override
    public boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    public z39 getListViewForSimpleGlass() {
        return this.a;
    }

    @Override
    public CharSequence a0() {
        VibeGramLocale.install();
        return VibeGramStrings.pick("Настройки VibeGram", "VibeGram Settings");
    }

    @Override
    public View createView(Context context) {
        this.screenContext = context != null ? context.getApplicationContext() : null;
        if (this.screenContext == null) {
            this.screenContext = context;
        }
        setHasOwnBackground(true);
        this.fragmentView = super.createView(context);
        if (this.a != null) {
            z39 listView = this.a;
            listView.y1();
            listView.setSectionsDrawBackground(true);
        }
        return this.fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void Z(ArrayList items, q4c adapter) {
        if (items == null) {
            return;
        }
        VibeGramLocale.install();
        renderedCategories.clear();
        Context context = resolveContext();
        List<VibeGramSettingsCategory> categories = VibeGramSettingsRegistry.getCategories();

        items.add(h3c.v(VibeGramStrings.pick("Категории", "Categories")));

        int nextId = CATEGORY_ID_BASE;
        for (int i = 0; i < categories.size(); i++) {
            VibeGramSettingsCategory category = categories.get(i);
            int rowId = nextId++;
            renderedCategories.put(rowId, category);

            int iconRes = resolveDrawable(
                    context,
                    category.getIconName(),
                    category.getFallbackIconRes()
            );
            CharSequence subtitle = category.getSubtitle(context);
            h3c row = d7a.i(
                    rowId,
                    category.getIconColorTop(),
                    category.getIconColorBottom(),
                    iconRes,
                    category.getTitle(),
                    subtitle != null ? subtitle : "",
                    null
            );
            if (row != null) {
                items.add(row);
            }
        }

        String footer = categories.size() <= 1
                ? VibeGramStrings.pick(
                        "Подключённые категории настроек патчей будут отображаться здесь.",
                        "Enabled patch settings categories will appear here."
                )
                : VibeGramStrings.pick(
                        "Изменения применяются сразу без перезапуска Telegram.",
                        "Changes apply immediately without restarting Telegram."
                );
        items.add(h3c.D(footer));
    }

    @Override
    public void b0(h3c item, View view) {
        if (item == null) {
            return;
        }
        VibeGramSettingsCategory category = renderedCategories.get(item.d);
        if (category == null) {
            return;
        }
        e screen = createGroupScreen(category);
        if (screen != null) {
            presentFragment(screen);
        }
    }

    @Override
    public boolean c0(h3c item, View view) {
        return false;
    }

    private static e createGroupScreen(VibeGramSettingsCategory category) {
        VibeGramSettingsCategory.ScreenFactory factory = category.getScreenFactory();
        if (factory != null) {
            e created = factory.createScreen(category.getId());
            if (created != null) {
                return created;
            }
        }
        String id = category.getId();
        if (VibeGramSettingsRegistry.CATEGORY_ABOUT.equals(id)) {
            return new VibeGramAboutGroupScreen();
        }
        if (VibeGramSettingsRegistry.CATEGORY_APPEARANCE.equals(id)) {
            return new VibeGramAppearanceGroupScreen();
        }
        if (VibeGramSettingsRegistry.CATEGORY_CHATS.equals(id)) {
            return new VibeGramChatsGroupScreen();
        }
        if (VibeGramSettingsRegistry.CATEGORY_PRIVACY.equals(id)) {
            return new VibeGramPrivacyGroupScreen();
        }
        return new VibeGramSettingsGroupScreen(id, category.getTitle());
    }

    private static int resolveDrawable(Context context, String name, int fallbackRes) {
        if (context != null && name != null && name.length() > 0) {
            Resources resources = context.getResources();
            if (resources != null) {
                int id = resources.getIdentifier(name, "drawable", context.getPackageName());
                if (id != 0) {
                    return id;
                }
            }
        }
        return fallbackRes;
    }

    private Context resolveContext() {
        Context ctx = getContext();
        return ctx != null ? ctx : this.screenContext;
    }

    private void refreshList() {
        if (this.a != null) {
            q4c adapter = ((v4c) this.a).h3;
            if (adapter != null) {
                adapter.O(false);
            }
        }
    }
}
