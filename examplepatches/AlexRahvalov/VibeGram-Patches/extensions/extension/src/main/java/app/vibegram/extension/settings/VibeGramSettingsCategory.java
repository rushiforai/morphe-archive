package app.vibegram.extension.settings;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.telegram.ui.ActionBar.e;

/**
 * Declarative descriptor for a Level-1 category inside the root VibeGram Settings screen.
 * Clicking a category opens its dedicated group screen (extending org.telegram.ui.ActionBar.e)
 * via Telegram's native presentFragment(...) navigation stack.
 */
public final class VibeGramSettingsCategory {
    public interface ScreenFactory {
        e createScreen(String categoryId);
    }

    private final String id;
    private final VibeGramStrings.TextProvider titleProvider;
    private final VibeGramSettingItem.ValueProvider subtitleProvider;
    private final String iconName;
    private final int fallbackIconRes;
    private final int iconColorTop;
    private final int iconColorBottom;
    private final List<VibeGramSettingsSection> sections;
    private final ScreenFactory screenFactory;

    public VibeGramSettingsCategory(
            String id,
            String title,
            VibeGramSettingItem.ValueProvider subtitleProvider,
            String iconName,
            int fallbackIconRes,
            int iconColorTop,
            int iconColorBottom,
            List<VibeGramSettingsSection> sections,
            ScreenFactory screenFactory
    ) {
        this(
                id,
                VibeGramStrings.literal(title),
                subtitleProvider,
                iconName,
                fallbackIconRes,
                iconColorTop,
                iconColorBottom,
                sections,
                screenFactory
        );
    }

    public VibeGramSettingsCategory(
            String id,
            VibeGramStrings.TextProvider titleProvider,
            VibeGramSettingItem.ValueProvider subtitleProvider,
            String iconName,
            int fallbackIconRes,
            int iconColorTop,
            int iconColorBottom,
            List<VibeGramSettingsSection> sections,
            ScreenFactory screenFactory
    ) {
        this.id = id;
        this.titleProvider = titleProvider;
        this.subtitleProvider = subtitleProvider;
        this.iconName = iconName;
        this.fallbackIconRes = fallbackIconRes;
        this.iconColorTop = iconColorTop;
        this.iconColorBottom = iconColorBottom;
        if (sections == null || sections.isEmpty()) {
            this.sections = Collections.emptyList();
        } else {
            this.sections = Collections.unmodifiableList(
                    new ArrayList<VibeGramSettingsSection>(sections)
            );
        }
        this.screenFactory = screenFactory;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        String resolved = titleProvider != null ? titleProvider.getText() : null;
        return resolved != null ? resolved : id;
    }

    public CharSequence getSubtitle(Context context) {
        return subtitleProvider != null ? subtitleProvider.getValue(context) : null;
    }

    public String getIconName() {
        return iconName;
    }

    public int getFallbackIconRes() {
        return fallbackIconRes;
    }

    public int getIconColorTop() {
        return iconColorTop;
    }

    public int getIconColorBottom() {
        return iconColorBottom;
    }

    public List<VibeGramSettingsSection> getSections() {
        return sections;
    }

    public ScreenFactory getScreenFactory() {
        return screenFactory;
    }
}
