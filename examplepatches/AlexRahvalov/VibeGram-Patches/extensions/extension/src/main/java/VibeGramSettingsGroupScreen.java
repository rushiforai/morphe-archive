import android.content.Context;
import android.content.Intent;
import android.util.SparseArray;
import android.view.View;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsCategory;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsSection;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;
import java.util.ArrayList;
import java.util.List;
import java.util.ArrayList;
import java.util.List;

/**
 * Base Level-2 group screen extending Telegram's UniversalFragment (Ls4c -> org.telegram.ui.ActionBar.e).
 * Renders the sections and settings items of a single VibeGram category with Telegram's native
 * SimpleActionBar, Back navigation, swipe-back gesture, rounded cards, and active theme.
 */
public class VibeGramSettingsGroupScreen extends s4c implements Runnable {
    private static final int ITEM_ID_BASE = 2000;

    private final String categoryId;
    private final String fallbackTitle;
    private final SparseArray<VibeGramSettingItem> renderedItems =
            new SparseArray<VibeGramSettingItem>();
    private final VibeGramBackupCoordinator backupCoordinator;
    private Context screenContext;

    public VibeGramSettingsGroupScreen(String categoryId, String fallbackTitle) {
        super();
        this.categoryId = categoryId;
        this.fallbackTitle = fallbackTitle;
        this.backupCoordinator = VibeGramSettingsRegistry.CATEGORY_ABOUT.equals(categoryId)
                ? new VibeGramBackupCoordinator(this, this)
                : null;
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
        VibeGramSettingsCategory category = VibeGramSettingsRegistry.getCategory(categoryId);
        if (category != null && category.getTitle() != null) {
            return category.getTitle();
        }
        return fallbackTitle != null
                ? fallbackTitle
                : VibeGramStrings.pick("Настройки VibeGram", "VibeGram Settings");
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
        if (backupCoordinator != null) {
            VibeGramSettingsRegistry.setBackupActionHandler(backupCoordinator);
        }
        refreshList(false);
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (backupCoordinator != null) {
            backupCoordinator.handleActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void Z(ArrayList items, q4c adapter) {
        if (items == null) {
            return;
        }
        VibeGramLocale.install();
        renderedItems.clear();
        VibeGramSettingsCategory category = VibeGramSettingsRegistry.getCategory(categoryId);
        if (category == null) {
            return;
        }

        Context context = resolveContext();
        int nextId = ITEM_ID_BASE;
        List<VibeGramSettingsSection> sections = category.getSections();
        for (int s = 0; s < sections.size(); s++) {
            VibeGramSettingsSection section = sections.get(s);
            String title = section.getTitle();
            if (title != null && title.length() > 0) {
                items.add(h3c.v(title));
            }

            List<VibeGramSettingItem> sectionItems = section.getItems();
            int visibleCount = 0;
            for (int i = 0; i < sectionItems.size(); i++) {
                VibeGramSettingItem item = sectionItems.get(i);
                if (!item.isVisible(context)) {
                    continue;
                }
                int rowId = nextId++;
                renderedItems.put(rowId, item);

                h3c row = buildRow(context, rowId, item);
                if (row != null) {
                    items.add(row);
                    visibleCount++;
                }
            }

            if (visibleCount > 0) {
                String footer = section.getFooter();
                items.add(h3c.D(footer != null && footer.length() > 0 ? footer : null));
            }
        }
    }

    private static h3c buildRow(Context context, int rowId, VibeGramSettingItem item) {
        VibeGramSettingItem.Type type = item.getType();
        if (type == VibeGramSettingItem.Type.TOGGLE) {
            h3c checkRow = h3c.i(rowId, item.getTitle());
            checkRow.e = VibeGramSettingsStore.getBoolean(
                    context,
                    item.getKey(),
                    item.getDefaultBoolean()
            );
            return checkRow;
        }
        if (type == VibeGramSettingItem.Type.ACTION) {
            CharSequence value = item.getValue(context);
            if (value != null && value.length() > 0) {
                return h3c.f(item.getTitle(), value, rowId);
            }
            return h3c.e(rowId, item.getTitle());
        }
        CharSequence infoValue = item.getValue(context);
        return h3c.f(item.getTitle(), infoValue != null ? infoValue : "", rowId);
    }

    @Override
    public void b0(h3c item, View view) {
        if (item == null) {
            return;
        }
        VibeGramSettingItem setting = renderedItems.get(item.d);
        if (setting == null) {
            return;
        }
        VibeGramSettingsRegistry.setHostActivity(getParentActivity());
        Context context = resolveContext();
        VibeGramSettingItem.Type type = setting.getType();
        if (type == VibeGramSettingItem.Type.TOGGLE) {
            VibeGramSettingsRegistry.clearResetFeedback();
            boolean newValue = VibeGramSettingsStore.toggleBoolean(
                    context,
                    setting.getKey(),
                    setting.getDefaultBoolean()
            );
            VibeGramSettingItem.OnToggleListener listener = setting.getToggleListener();
            if (listener != null) {
                listener.onToggle(context, newValue);
            }
            refreshList(true);
        } else if (type == VibeGramSettingItem.Type.ACTION) {
            VibeGramSettingItem.OnActionClickListener listener = setting.getActionClickListener();
            if (listener != null) {
                listener.onClick(context, this);
            }
        }
    }

    @Override
    public boolean c0(h3c item, View view) {
        return false;
    }

    @Override
    public void run() {
        refreshList(true);
    }

    private Context resolveContext() {
        Context ctx = getContext();
        return ctx != null ? ctx : this.screenContext;
    }

    private void refreshList(boolean animated) {
        if (this.a != null) {
            q4c adapter = ((v4c) this.a).h3;
            if (adapter != null) {
                adapter.O(animated);
            }
        }
    }
}
