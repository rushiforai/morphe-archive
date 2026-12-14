package dev.utaa.linimal.extension.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.utaa.linimal.extension.config.LinimalFeature;

/**
 * 初回・更新後チュートリアルのステップ進行とおすすめ機能の選別を管理します。
 *
 * <p>Android API に依存しないため、local JVM test で全ステップ遷移と機能選別を検証できます。</p>
 */
public final class TutorialFlow {
    public enum Step {
        WELCOME,
        QUICK_SETUP,
        TIPS,
        GITHUB_STAR,
        READY,
        UPDATES;

        static Step fromId(String id) {
            if (id == null) {
                return WELCOME;
            }
            for (Step step : values()) {
                if (step.name().equals(id)) {
                    return step;
                }
            }
            return WELCOME;
        }
    }

    /** かんたん設定ステップに並べる、代表的な任意機能。 */
    private static final List<LinimalFeature> QUICK_SETUP_FEATURES = Collections.unmodifiableList(
            Arrays.asList(
                    LinimalFeature.READ_WITHOUT_RECEIPT,
                    LinimalFeature.NOTIFICATION_READ_WITHOUT_RECEIPT,
                    LinimalFeature.READ_RECEIPT_READERS_ICONS,
                    LinimalFeature.READ_RECEIPT_READERS_TAP,
                    LinimalFeature.KEEP_UNSENT_MESSAGES,
                    LinimalFeature.AMOLED_THEME,
                    LinimalFeature.EXTERNAL_BROWSER));

    private static final List<Step> GUIDE = Arrays.asList(
            Step.WELCOME, Step.QUICK_SETUP, Step.TIPS, Step.GITHUB_STAR, Step.READY);
    private final List<Step> steps;
    private int index;

    public TutorialFlow() {
        this(false, false, null);
    }

    TutorialFlow(boolean autoLaunched, boolean initialGuidePending, String savedStep) {
        // 最終ページではすでに確認済み。回転時は保存済みの画面を優先し、更新画面に切り替えません。
        boolean updates = autoLaunched && (savedStep == null
                ? !initialGuidePending : Step.UPDATES.name().equals(savedStep));
        steps = updates ? Collections.singletonList(Step.UPDATES) : GUIDE;
        restore(savedStep);
    }

    public Step getCurrentStep() {
        return steps.get(index);
    }

    public int getCurrentIndex() {
        return index;
    }

    public int getTotalSteps() {
        return steps.size();
    }

    public boolean isFirst() {
        return index == 0;
    }

    public boolean isLast() {
        return index == steps.size() - 1;
    }

    /** 次のステップへ進みます。すでに最終ステップなら false です。 */
    public boolean next() {
        if (isLast()) {
            return false;
        }
        index++;
        return true;
    }

    /** 前のステップへ戻ります。先頭ステップなら false です。 */
    public boolean previous() {
        if (isFirst()) {
            return false;
        }
        index--;
        return true;
    }

    public String serialize() {
        return getCurrentStep().name();
    }

    public void restore(String stepId) {
        index = Math.max(0, steps.indexOf(Step.fromId(stepId)));
    }

    /**
     * かんたん設定に表示する機能一覧を、patch-status に存在する項目だけで返します。
     * 順序は {@link #QUICK_SETUP_FEATURES} に従います。
     */
    public static List<FeatureCatalog.Entry> quickSetupEntries(List<String> installedFeatureIds) {
        return installedEntries(QUICK_SETUP_FEATURES, installedFeatureIds);
    }

    static List<FeatureCatalog.Entry> installedEntries(
            List<LinimalFeature> features, List<String> installedFeatureIds) {
        if (installedFeatureIds == null || installedFeatureIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<FeatureCatalog.Entry> entries = new ArrayList<>();
        for (LinimalFeature feature : features) {
            if (!installedFeatureIds.contains(feature.getFeatureId())) {
                continue;
            }
            FeatureCatalog.Entry entry = findCatalogEntry(feature);
            if (entry != null) {
                entries.add(entry);
            }
        }
        return entries;
    }

    private static FeatureCatalog.Entry findCatalogEntry(LinimalFeature feature) {
        for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
            if (entry.getFeature() == feature) {
                return entry;
            }
        }
        return null;
    }
}
