package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.view.View;
import java.util.*;

public final class GboardPatchesSettingsContract {
    public static final String ROOT_SECTION_KEYBOARD = "keyboard", ROOT_SECTION_VOICE_INPUT = "voice_input";
    public static final String ROOT_SECTION_CLIPBOARD_SHARING = "clipboard_sharing", ROOT_SECTION_SYSTEM = "system";

    public interface Feature {
        String getEntryTitle();
        String getEntrySummary();
        default void openRootEntry(FeatureHost host) { openFeature(host, this); }
        default boolean isAvailable(Context context) { return true; }
        default boolean requiresOfflineSpeechLanguages() { return false; }
        default List<Feature> getNavigationChildren() { return Collections.emptyList(); }
        default void onVisible(FeatureHost host) { }
        default void onHidden(FeatureHost host) { }
        default boolean updatesDuringKeyboardPreview() { return false; }
        default int getEntryIcon() { return GboardPatchesIcons.NONE; }
        default String getEntryTone() { return null; }
        default String getRootSectionKey() { return ROOT_SECTION_KEYBOARD; }
        default boolean showRootEntryToggle() { return false; }
        default String getEntryBadge(Context context) { return null; }
        default Boolean isEntryActive(Context context) { return null; }
        Screen buildScreen(FeatureHost host);
    }

    public interface Intent { void apply(Host host); }
    public interface FeatureHost {
        Context getContext();
        default OfflineSpeechLanguages getOfflineSpeechLanguages() { return OfflineSpeechLanguages.loading(); }
        void submit(Intent intent);
    }
    public interface CustomViewFactory { View create(FeatureHost host); }

    public interface Host extends FeatureHost {
        @Override default void submit(Intent intent) { if (intent != null) intent.apply(this); }
        void refresh();
        void openFeature(Feature feature);
        default void openExternalUrl(String url) { throw new UnsupportedOperationException("External URL navigation is unavailable"); }
        default void openSpeechRecognitionAndSynthesisStoreListing() { throw new UnsupportedOperationException("Speech Recognition & Synthesis store navigation is unavailable"); }
        default void openLiveTranscribeLanguageManager() { throw new UnsupportedOperationException("Live Transcribe navigation is unavailable"); }
        default void openTargetSettingsHeader(int headerKeyResourceId) { throw new UnsupportedOperationException("Target settings navigation is unavailable"); }
        void showChoiceDialog(String title, String[] labels, String[] values, String currentValue, String customValue, Runnable customAction, StringValueConsumer valueConsumer);
        default void showMultiChoiceDialog(String title, String[] labels, String[] values, boolean[] initiallySelected, String positiveLabel, StringListConsumer valueConsumer) {
            throw new UnsupportedOperationException("Multi-choice dialog is unavailable");
        }
        void showPositiveIntegerDialog(String title, String hint, int initialValue, PositiveIntegerConsumer consumer);
        void showTextInputDialog(String title, String hint, String initialValue, TextValueConsumer consumer);
        void showPreviewDialog(PreviewSpec previewSpec);
        void showManagedDialog(ManagedDialogAction action);
        void createTextDocument(String fileName, String mimeType, String text, Runnable completionAction);
        void openTextDocument(String[] mimeTypes, StringValueConsumer valueConsumer);
        default void createBinaryDocument(String fileName, String mimeType, byte[] data, Runnable completionAction) {
            throw new UnsupportedOperationException("Binary document export is unavailable");
        }
        default void openBinaryDocument(String[] mimeTypes, BinaryDocumentConsumer documentConsumer) {
            throw new UnsupportedOperationException("Binary document import is unavailable");
        }
        default void openBinaryDocument(String[] mimeTypes, int maxBytes, BinaryDocumentConsumer documentConsumer) {
            throw new UnsupportedOperationException("Bounded document import is unavailable");
        }
        default void requestTargetRestart() { throw new UnsupportedOperationException("Target restart is unavailable"); }
        default void openDocumentTree(String initialTreeUri, StringValueConsumer valueConsumer) { throw new UnsupportedOperationException("Folder picker is unavailable"); }
        default void requestRuntimePermission(String permission, BooleanValueConsumer resultConsumer) { if (resultConsumer != null) resultConsumer.accept(false); }
        default void openAllFilesAccessSettings(String unavailableMessage) { throw new UnsupportedOperationException("All files access settings are unavailable"); }
        default void openBatteryOptimizationSettings(String unavailableMessage) { throw new UnsupportedOperationException("Battery optimization settings are unavailable"); }
        default void showMessage(String message) { }
    }

    public static void refresh(FeatureHost host) { submit(host, Host::refresh); }
    public static void openFeature(FeatureHost host, Feature feature) { submit(host, a -> a.openFeature(feature)); }
    public static void openExternalUrl(FeatureHost host, String url) { submit(host, a -> a.openExternalUrl(url)); }
    public static void openSpeechRecognitionAndSynthesisStoreListing(FeatureHost host) { submit(host, Host::openSpeechRecognitionAndSynthesisStoreListing); }
    public static void openLiveTranscribeLanguageManager(FeatureHost host) { submit(host, Host::openLiveTranscribeLanguageManager); }
    public static void openTargetSettingsHeader(FeatureHost host, int headerKeyResourceId) { submit(host, adapter -> adapter.openTargetSettingsHeader(headerKeyResourceId)); }
    public static void showChoiceDialog(FeatureHost host, String t, String[] l, String[] v, String cv, String custV, Runnable ca, StringValueConsumer vc) { submit(host, a -> a.showChoiceDialog(t, l, v, cv, custV, ca, vc)); }
    public static void showMultiChoiceDialog(FeatureHost host, String t, String[] l, String[] v, boolean[] sel, String pl, StringListConsumer vc) { submit(host, a -> a.showMultiChoiceDialog(t, l, v, sel, pl, vc)); }
    public static void showPositiveIntegerDialog(FeatureHost host, String t, String h, int iv, PositiveIntegerConsumer c) { submit(host, a -> a.showPositiveIntegerDialog(t, h, iv, c)); }
    public static void showTextInputDialog(FeatureHost host, String t, String h, String iv, TextValueConsumer c) { submit(host, a -> a.showTextInputDialog(t, h, iv, c)); }
    public static void showPreviewDialog(FeatureHost host, PreviewSpec s) { submit(host, a -> a.showPreviewDialog(s)); }
    public static void showManagedDialog(FeatureHost host, ManagedDialogAction act) { submit(host, a -> a.showManagedDialog(act)); }
    public static void createTextDocument(FeatureHost host, String f, String m, String txt, Runnable ca) { submit(host, a -> a.createTextDocument(f, m, txt, ca)); }
    public static void openTextDocument(FeatureHost host, String[] m, StringValueConsumer vc) { submit(host, a -> a.openTextDocument(m, vc)); }
    public static void createBinaryDocument(FeatureHost host, String f, String m, byte[] d, Runnable ca) { submit(host, a -> a.createBinaryDocument(f, m, d, ca)); }
    public static void openBinaryDocument(FeatureHost host, String[] m, BinaryDocumentConsumer dc) { submit(host, a -> a.openBinaryDocument(m, dc)); }
    public static void openBinaryDocument(FeatureHost host, String[] m, int maxBytes, BinaryDocumentConsumer dc) { submit(host, a -> a.openBinaryDocument(m, maxBytes, dc)); }
    public static void requestTargetRestart(FeatureHost host) { submit(host, Host::requestTargetRestart); }
    public static void openDocumentTree(FeatureHost host, String uri, StringValueConsumer vc) { submit(host, a -> a.openDocumentTree(uri, vc)); }
    public static void requestRuntimePermission(FeatureHost host, String p, BooleanValueConsumer rc) { submit(host, a -> a.requestRuntimePermission(p, rc)); }
    public static void openAllFilesAccessSettings(FeatureHost host, String msg) { submit(host, a -> a.openAllFilesAccessSettings(msg)); }
    public static void openBatteryOptimizationSettings(FeatureHost host, String msg) { submit(host, a -> a.openBatteryOptimizationSettings(msg)); }
    public static void showMessage(FeatureHost host, String msg) { submit(host, a -> a.showMessage(msg)); }
    private static void submit(FeatureHost host, Intent intent) { if (host != null) host.submit(intent); }

    public static final class OfflineSpeechLanguages {
        public enum Status { LOADING, AVAILABLE, UNSUPPORTED, UNAVAILABLE, ERROR }
        private final Status status; private final List<String> languageTags;
        private OfflineSpeechLanguages(Status status, List<String> tags) {
            this.status = status == null ? Status.ERROR : status;
            this.languageTags = Collections.unmodifiableList(tags == null ? Collections.emptyList() : new ArrayList<>(tags));
        }
        public static OfflineSpeechLanguages loading() { return new OfflineSpeechLanguages(Status.LOADING, Collections.emptyList()); }
        public static OfflineSpeechLanguages available(List<String> tags) { return new OfflineSpeechLanguages(Status.AVAILABLE, tags); }
        public static OfflineSpeechLanguages unsupported() { return new OfflineSpeechLanguages(Status.UNSUPPORTED, Collections.emptyList()); }
        public static OfflineSpeechLanguages unavailable() { return new OfflineSpeechLanguages(Status.UNAVAILABLE, Collections.emptyList()); }
        public static OfflineSpeechLanguages error() { return new OfflineSpeechLanguages(Status.ERROR, Collections.emptyList()); }
        public Status getStatus() { return status; }
        public List<String> getLanguageTags() { return languageTags; }
    }

    public interface StringValueConsumer { void accept(String value); }
    public interface StringListConsumer { void accept(List<String> values); }
    public interface BinaryDocumentConsumer { void accept(BinaryDocument document); }
    public interface PositiveIntegerConsumer { void accept(int value); }
    public interface TextValueConsumer { void accept(String value); }
    public interface BooleanValueConsumer { void accept(boolean value); }
    public interface ManagedDialogAction { boolean show(Runnable onDismiss); }
    public interface ToggleAction { void accept(boolean value); }
    public interface IntValueConsumer { void accept(int value); }
    public interface IntValueFormatter { String format(int value); }

    public static final class BinaryDocument {
        private final String displayName, mimeType; private final byte[] data;
        public BinaryDocument(String displayName, String mimeType, byte[] data) {
            this.displayName = displayName; this.mimeType = mimeType; this.data = data == null ? new byte[0] : data.clone();
        }
        public String getDisplayName() { return displayName; }
        public String getMimeType() { return mimeType; }
        public byte[] getData() { return data.clone(); }
    }

    public enum PreviewLayout { SIDE_BY_SIDE, STACKED }
    public enum SectionStyle { DEFAULT, ADVANCED, FULL_BLEED }
    public enum StatusTone { NEUTRAL, INFO, WARNING }
    public enum RefreshScope { NONE, FULL_SCREEN, LIVE_STATUS_ONLY }
    public enum PanelStyle { CARD, FLAT }
    public enum ToolbarIcon { DELETE }

    public static final class ToolbarAction {
        private final String contentDescription; private final ToolbarIcon icon; private final Runnable action;
        public ToolbarAction(String d, ToolbarIcon i, Runnable a) { contentDescription = d; icon = i; action = a; }
        public String getContentDescription() { return contentDescription; }
        public ToolbarIcon getIcon() { return icon; }
        public Runnable getAction() { return action; }
    }

    public static final class RefreshPolicy {
        private static final RefreshPolicy NONE = new RefreshPolicy(0L, RefreshScope.NONE);
        private final long intervalMs; private final RefreshScope scope;
        public RefreshPolicy(long intervalMs, RefreshScope scope) { this.intervalMs = Math.max(0L, intervalMs); this.scope = scope == null ? RefreshScope.NONE : scope; }
        public long getIntervalMs() { return intervalMs; }
        public RefreshScope getScope() { return scope; }
        public boolean isLiveStatusOnly() { return scope == RefreshScope.LIVE_STATUS_ONLY; }
        public static RefreshPolicy none() { return NONE; }
        public static RefreshPolicy fullScreen(long intervalMs) { return new RefreshPolicy(intervalMs, RefreshScope.FULL_SCREEN); }
        public static RefreshPolicy liveStatusOnly(long intervalMs) { return new RefreshPolicy(intervalMs, RefreshScope.LIVE_STATUS_ONLY); }
    }

    public abstract static class PreviewMedia {
        private final String caption;
        protected PreviewMedia(String caption) { this.caption = caption; }
        public String getCaption() { return caption; }
    }
    public static final class PreviewImage extends PreviewMedia {
        private final String assetPath;
        public PreviewImage(String assetPath, String caption) { super(caption); this.assetPath = assetPath; }
        public String getAssetPath() { return assetPath; }
    }
    public static final class PreviewVideo extends PreviewMedia {
        private final String assetPath;
        public static PreviewVideo fromAsset(String assetPath, String caption) { return new PreviewVideo(assetPath, caption); }
        private PreviewVideo(String assetPath, String caption) { super(caption); this.assetPath = assetPath; }
        public String getAssetPath() { return assetPath; }
    }

    public static final class PreviewSpec {
        private final String title, message; private final PreviewLayout layout; private final List<PreviewMedia> mediaItems;
        public PreviewSpec(String t, String m, PreviewMedia... items) { this(t, m, PreviewLayout.SIDE_BY_SIDE, Arrays.asList(items)); }
        public PreviewSpec(String t, String m, PreviewLayout l, PreviewMedia... items) { this(t, m, l, Arrays.asList(items)); }
        public PreviewSpec(String t, String m, List<? extends PreviewMedia> items) { this(t, m, PreviewLayout.SIDE_BY_SIDE, items); }
        public PreviewSpec(String t, String m, PreviewLayout l, List<? extends PreviewMedia> items) {
            title = t; message = m; layout = l; mediaItems = Collections.unmodifiableList(new ArrayList<>(items));
        }
        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public PreviewLayout getLayout() { return layout; }
        public List<PreviewMedia> getMediaItems() { return mediaItems; }
        public boolean hasVideo() { for (PreviewMedia m : mediaItems) if (m instanceof PreviewVideo) return true; return false; }
    }

    public static final class RowDecoration {
        private int leadingIcon = GboardPatchesIcons.NONE; private String leadingTone; private ToggleRow entryToggle;
        public RowDecoration leadingIcon(int icon, String tone) { leadingIcon = icon; leadingTone = tone; return this; }
        public RowDecoration entryToggle(ToggleRow toggle) { entryToggle = toggle; return this; }
        public int getLeadingIcon() { return leadingIcon; }
        public String getLeadingTone() { return leadingTone; }
        public ToggleRow getEntryToggle() { return entryToggle; }
    }

    public static final class StatusBlock {
        private final String title, summary; private final StatusTone tone;
        public StatusBlock(String title, String summary) { this(title, summary, StatusTone.NEUTRAL); }
        public StatusBlock(String t, String s, StatusTone tn) { title = t; summary = s; tone = tn == null ? StatusTone.NEUTRAL : tn; }
        public String getTitle() { return title; }
        public String getSummary() { return summary; }
        public StatusTone getTone() { return tone; }
    }

    public static final class Section {
        private final String title, description; private final SectionStyle style; private final List<Row> items;
        public Section(String title, List<? extends Row> items) { this(title, null, SectionStyle.DEFAULT, items); }
        public Section(String t, String d, SectionStyle st, List<? extends Row> items) {
            title = t; description = d; style = st == null ? SectionStyle.DEFAULT : st;
            this.items = Collections.unmodifiableList(new ArrayList<>(items));
        }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public SectionStyle getStyle() { return style; }
        public List<Row> getItems() { return items; }
    }

    public static final class Screen {
        private final String toolbarTitle, headerBadge, headerTitle, headerSummary;
        private final List<StatusBlock> statusBlocks; private final List<Section> sections;
        private final RefreshPolicy refreshPolicy; private final PanelStyle panelStyle;
        private final CommandRow primaryAction; private final List<ToolbarAction> toolbarActions;
        private boolean masterToggleFirst; private final boolean fullBleed;
        public Screen(String tt, String hb, String ht, String hs, List<Row> rows) {
            this(tt, hb, ht, hs, Collections.emptyList(), rows.isEmpty() ? Collections.emptyList() : Collections.singletonList(new Section(null, rows)),
                    RefreshPolicy.none(), PanelStyle.FLAT, null);
        }
        public Screen(String tt, String hb, String ht, String hs, List<Row> rows, long refreshMs) {
            this(tt, hb, ht, hs, Collections.emptyList(), rows.isEmpty() ? Collections.emptyList() : Collections.singletonList(new Section(null, rows)),
                    refreshMs > 0L ? RefreshPolicy.fullScreen(refreshMs) : RefreshPolicy.none(), PanelStyle.FLAT, null);
        }
        public Screen(String tt, String hb, String ht, String hs, List<StatusBlock> sb, List<Section> sec) { this(tt, hb, ht, hs, sb, sec, RefreshPolicy.none(), PanelStyle.FLAT, null); }
        public Screen(String tt, String hb, String ht, String hs, List<StatusBlock> sb, List<Section> sec, RefreshPolicy rp) { this(tt, hb, ht, hs, sb, sec, rp, PanelStyle.FLAT, null); }
        public Screen(String tt, String hb, String ht, String hs, List<StatusBlock> sb, List<Section> sec, RefreshPolicy rp, PanelStyle ps) { this(tt, hb, ht, hs, sb, sec, rp, ps, null); }
        public Screen(String tt, String hb, String ht, String hs, List<StatusBlock> sb, List<Section> sec, RefreshPolicy rp, PanelStyle ps, CommandRow pa) {
            this(tt, hb, ht, hs, sb, sec, rp, ps, pa, Collections.emptyList(), false);
        }
        public Screen(String tt, String hb, String ht, String hs, List<StatusBlock> sb, List<Section> sec, RefreshPolicy rp, PanelStyle ps,
                CommandRow pa, List<ToolbarAction> ta, boolean fullBleed) {
            toolbarTitle = tt; headerBadge = hb; headerTitle = ht; headerSummary = hs;
            statusBlocks = Collections.unmodifiableList(new ArrayList<>(sb)); sections = Collections.unmodifiableList(new ArrayList<>(sec));
            refreshPolicy = rp == null ? RefreshPolicy.none() : rp; panelStyle = ps == null ? PanelStyle.FLAT : ps;
            primaryAction = pa; toolbarActions = Collections.unmodifiableList(new ArrayList<>(ta == null ? Collections.emptyList() : ta));
            this.fullBleed = fullBleed;
        }
        public String getToolbarTitle() { return toolbarTitle; }
        public String getHeaderBadge() { return headerBadge; }
        public String getHeaderTitle() { return headerTitle; }
        public String getHeaderSummary() { return headerSummary; }
        public List<StatusBlock> getStatusBlocks() { return statusBlocks; }
        public Screen setMasterToggleFirst(boolean first) { masterToggleFirst = first; return this; }
        public boolean isMasterToggleFirst() { return masterToggleFirst; }
        public List<Section> getSections() { return sections; }
        public RefreshPolicy getRefreshPolicy() { return refreshPolicy; }
        public PanelStyle getPanelStyle() { return panelStyle; }
        public CommandRow getPrimaryAction() { return primaryAction; }
        public List<ToolbarAction> getToolbarActions() { return toolbarActions; }
        public boolean isFullBleed() { return fullBleed; }
        public long getRefreshIntervalMs() { return refreshPolicy.getIntervalMs(); }
        public List<Row> getRows() {
            List<Row> rows = new ArrayList<>();
            for (Section section : sections) rows.addAll(section.getItems());
            return Collections.unmodifiableList(rows);
        }
    }

    public abstract static class Row {
        private final CharSequence title; private final String summary; private final boolean enabled; private final PreviewSpec previewSpec;
        private RowDecoration decoration; private String restartKey; private Boolean masterToggle;
        protected Row(CharSequence t, String s, boolean en) { this(t, s, en, null); }
        protected Row(CharSequence t, String s, boolean en, PreviewSpec ps) { title = t; summary = s; enabled = en; previewSpec = ps; }
        public CharSequence getTitle() { return title; }
        public String getSummary() { return summary; }
        public boolean isEnabled() { return enabled; }
        public PreviewSpec getPreviewSpec() { return previewSpec; }
        public RowDecoration getDecoration() { return decoration; }
        public Row setDecoration(RowDecoration decoration) { this.decoration = decoration; return this; }
        public Row setRestartRequired(String restartKey) { this.restartKey = restartKey == null || restartKey.isEmpty() ? null : restartKey; return this; }
        public String getRestartKey() { return restartKey; }
        public boolean isRestartRequired() { return restartKey != null; }
        public Row setMasterToggle(boolean masterToggle) { this.masterToggle = masterToggle; return this; }
        public Boolean isMasterToggleExplicit() { return masterToggle; }
        public boolean isMasterToggle() { return masterToggle != null && masterToggle; }
    }

    public static final class CustomViewRow extends Row {
        private final CustomViewFactory viewFactory;
        public CustomViewRow(CustomViewFactory viewFactory) { super("", "", true); this.viewFactory = viewFactory; }
        public CustomViewFactory getViewFactory() { return viewFactory; }
    }
    public static class NavigationRow extends Row {
        private final Runnable action; private final String trailingText; private final boolean showChevron;
        public NavigationRow(CharSequence t, String s, boolean en, Runnable act) { this(t, s, null, en, act, null, true); }
        public NavigationRow(CharSequence t, String s, String tr, boolean en, Runnable act) { this(t, s, tr, en, act, null, true); }
        public NavigationRow(CharSequence t, String s, String tr, boolean en, Runnable act, boolean chev) { this(t, s, tr, en, act, null, chev); }
        public NavigationRow(CharSequence t, String s, String tr, boolean en, Runnable act, PreviewSpec ps) { this(t, s, tr, en, act, ps, true); }
        public NavigationRow(CharSequence t, String s, String tr, boolean en, Runnable act, PreviewSpec ps, boolean chev) {
            super(t, s, en, ps); action = act; trailingText = tr; showChevron = chev;
        }
        public Runnable getAction() { return action; }
        public String getTrailingText() { return trailingText; }
        public boolean shouldShowChevron() { return showChevron; }
    }
    public static class ToggleRow extends Row {
        private final boolean checked; private final ToggleAction toggleAction;
        public ToggleRow(CharSequence t, String s, boolean en, boolean chk, ToggleAction ta) { this(t, s, en, chk, ta, null); }
        public ToggleRow(CharSequence t, String s, boolean en, boolean chk, ToggleAction ta, PreviewSpec ps) { super(t, s, en, ps); checked = chk; toggleAction = ta; }
        public boolean isChecked() { return checked; }
        public ToggleAction getToggleAction() { return toggleAction; }
    }
    public static class SelectorRow extends Row {
        private final String currentValue; private final Runnable action;
        public SelectorRow(CharSequence t, String s, String cv, boolean en, Runnable act) { this(t, s, cv, en, act, null); }
        public SelectorRow(CharSequence t, String s, String cv, boolean en, Runnable act, PreviewSpec ps) { super(t, s, en, ps); currentValue = cv; action = act; }
        public String getCurrentValue() { return currentValue; }
        public Runnable getAction() { return action; }
    }
    public static class SliderRow extends Row {
        private final int min, max, step, value; private final IntValueFormatter valueFormatter; private final IntValueConsumer changeAction;
        private IntValueConsumer previewAction; private Integer defaultValue; private String resetLabel, minLabel, maxLabel;
        public SliderRow(CharSequence t, String s, int min, int max, int step, int val, boolean en, IntValueFormatter fmt, IntValueConsumer chg) {
            this(t, s, min, max, step, val, en, fmt, chg, null);
        }
        public SliderRow(CharSequence t, String s, int min, int max, int step, int val, boolean en, IntValueFormatter fmt, IntValueConsumer chg, PreviewSpec ps) {
            super(t, s, en, ps); this.min = Math.min(min, max); this.max = Math.max(min, max); this.step = Math.max(1, step);
            this.value = snapValue(val, this.min, this.max, this.step); this.valueFormatter = fmt; this.changeAction = chg;
        }
        public int getMin() { return min; }
        public int getMax() { return max; }
        public int getStep() { return step; }
        public int getValue() { return value; }
        public IntValueFormatter getValueFormatter() { return valueFormatter; }
        public IntValueConsumer getChangeAction() { return changeAction; }
        public SliderRow setPreviewAction(IntValueConsumer previewAction) { this.previewAction = previewAction; return this; }
        public IntValueConsumer getPreviewAction() { return previewAction; }
        public SliderRow setDefaultValue(int def, String label) { defaultValue = Integer.valueOf(snapValue(def, min, max, step)); resetLabel = label; return this; }
        public Integer getDefaultValue() { return defaultValue; }
        public String getResetLabel() { return resetLabel; }
        public SliderRow setRangeLabels(String minLabel, String maxLabel) { this.minLabel = minLabel; this.maxLabel = maxLabel; return this; }
        public String getMinLabel() { return minLabel; }
        public String getMaxLabel() { return maxLabel; }
        public String formatValue(int rawValue) {
            int snapped = snapValue(rawValue, min, max, step);
            if (valueFormatter != null) try { String f = valueFormatter.format(snapped); if (f != null) return f; } catch (Throwable ignored) { }
            return Integer.toString(snapped);
        }
        public int snap(int rawValue) { return snapValue(rawValue, min, max, step); }
        private static int snapValue(int rawValue, int min, int max, int step) {
            int c = Math.max(min, Math.min(max, rawValue));
            return (step <= 1 || max == min) ? c : Math.max(min, Math.min(max, min + Math.round((float) (c - min) / step) * step));
        }
    }
    public static class DetailRow extends Row {
        private final boolean monospace;
        public DetailRow(CharSequence t, String s, boolean en) { this(t, s, en, false); }
        public DetailRow(CharSequence t, String s, boolean en, boolean mono) { super(t, s, en); monospace = mono; }
        public boolean isMonospace() { return monospace; }
    }
    public static class CommandRow extends Row {
        private final Runnable action;
        public CommandRow(CharSequence t, String s, boolean en, Runnable act) { this(t, s, en, act, null); }
        public CommandRow(CharSequence t, String s, boolean en, Runnable act, PreviewSpec ps) { super(t, s, en, ps); action = act; }
        public Runnable getAction() { return action; }
    }
    public static final class SearchRow extends CommandRow {
        public SearchRow(CharSequence t, String s, Runnable act) { super(t, s, true, act); }
    }
    public static final class DangerRow extends CommandRow {
        private final String confirmTitle, confirmMessage;
        public DangerRow(CharSequence t, String s, boolean en, Runnable act, String ct, String cm) { super(t, s, en, act); confirmTitle = ct; confirmMessage = cm; }
        public String getConfirmTitle() { return confirmTitle; }
        public String getConfirmMessage() { return confirmMessage; }
    }
    public static final class ActionRow extends Row {
        private final Runnable action; private final boolean showChevron;
        public ActionRow(CharSequence t, String s, boolean en, Runnable act) { this(t, s, en, true, act, null); }
        public ActionRow(CharSequence t, String s, boolean en, boolean chev, Runnable act) { this(t, s, en, chev, act, null); }
        public ActionRow(CharSequence t, String s, boolean en, Runnable act, PreviewSpec ps) { this(t, s, en, true, act, ps); }
        public ActionRow(CharSequence t, String s, boolean en, boolean chev, Runnable act, PreviewSpec ps) { super(t, s, en, ps); action = act; showChevron = chev; }
        public Runnable getAction() { return action; }
        public boolean shouldShowChevron() { return showChevron; }
    }
    public static final class InfoRow extends Row {
        public InfoRow(CharSequence t, String s, boolean en) { super(t, s, en); }
        public InfoRow(CharSequence t, String s, boolean en, PreviewSpec ps) { super(t, s, en, ps); }
    }
    public static final class SwitchRow extends Row {
        private final boolean checked; private final ToggleAction toggleAction;
        public SwitchRow(CharSequence t, String s, boolean en, boolean chk, ToggleAction ta) { this(t, s, en, chk, ta, null); }
        public SwitchRow(CharSequence t, String s, boolean en, boolean chk, ToggleAction ta, PreviewSpec ps) { super(t, s, en, ps); checked = chk; toggleAction = ta; }
        public boolean isChecked() { return checked; }
        public ToggleAction getToggleAction() { return toggleAction; }
    }
    private GboardPatchesSettingsContract() { }
}
