package dev.jason.gboardpatches.extension.clipboard;

import android.content.Context;
import android.text.TextUtils;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.*;

final class GboardClipboardUiHookAdapter {
    private final GboardClipboardRuntimeSupport support;
    private final GboardClipboardMaxCountFeature maxCountFeature;
    private final GboardClipboardPreviewLinesFeature previewLinesFeature;
    private final GboardClipboardCountdownFeature countdownFeature;
    private final GboardClipboardCreationTimeFeature creationTimeFeature;
    private final GboardClipboardOrderIndexFeature orderIndexFeature;
    private final GboardClipboardCardPreviewFeature cardPreviewFeature;
    private final GboardClipboardSensitiveContentFeature sensitiveContentFeature;
    private final GboardClipboardLoaderHookAdapter loaderHookAdapter;

    GboardClipboardUiHookAdapter(GboardClipboardRuntimeSupport support, GboardClipboardMaxCountFeature maxCountFeature,
            GboardClipboardPreviewLinesFeature previewLinesFeature, GboardClipboardCountdownFeature countdownFeature,
            GboardClipboardCreationTimeFeature creationTimeFeature, GboardClipboardOrderIndexFeature orderIndexFeature,
            GboardClipboardCardPreviewFeature cardPreviewFeature, GboardClipboardSensitiveContentFeature sensitiveContentFeature,
            GboardClipboardLoaderHookAdapter loaderHookAdapter) {
        this.support = support; this.maxCountFeature = maxCountFeature; this.previewLinesFeature = previewLinesFeature;
        this.countdownFeature = countdownFeature; this.creationTimeFeature = creationTimeFeature;
        this.orderIndexFeature = orderIndexFeature; this.cardPreviewFeature = cardPreviewFeature;
        this.sensitiveContentFeature = sensitiveContentFeature; this.loaderHookAdapter = loaderHookAdapter;
    }

    void beforeItemBind(Object receiver, Object holderObject, int position) { cardPreviewFeature.beforeItemBind(receiver, position); }

    void afterAdapterTrim(Object receiver) {
        support.runSafely("run clipboard adapter trim", () -> {
            if (receiver == null) return;
            support.registerContextFromReceiver(receiver);
            if (support.isClipboardEnabled()) enforceAdapterTrim(receiver);
        });
    }

    void afterItemBind(Object receiver, Object holderObject, int position) {
        cardPreviewFeature.afterItemBind();
        support.runSafely("bind clipboard metadata label", () -> {
            if (receiver != null) { support.registerContextFromReceiver(receiver); bindClipboardMetadataLabel(receiver, holderObject, position); }
        });
    }

    void onCountdownTick(GboardClipboardRuntimeSupport.CountdownBinding binding) {
        support.runSafely("update clipboard countdown label", () -> {
            TextView view = binding.textView();
            if (binding.disposed || view == null || support.activeCountdownByTextView.get(view) != binding) return;
            if (!view.isAttachedToWindow()) { binding.onViewDetachedFromWindow(view); return; }
            if (!binding.isVisible(view)) { view.removeCallbacks(binding); binding.wasVisible = false; return; }
            updateClipboardMetadataLabel(binding);
        });
    }

    private void enforceAdapterTrim(Object receiver) throws Throwable {
        GboardClipboardRuntimeSupport.ReflectionHandles h = support.reflectionHandles(receiver.getClass().getClassLoader());
        List<Object> items = adapterItems(h, receiver);
        Context context = (items == null || items.isEmpty()) ? null : support.adapterContext(h, receiver);
        if (context == null) return;
        GboardClipboardRuntimeSupport.RuntimeSettings settings = support.runtimeSettings();
        int recentCount = h.adapterRecentCountField.getInt(receiver), pinnedVisibleCount = h.adapterPinnedVisibleCountField.getInt(receiver);
        int stockGroupCount = distinctTimestampCountForAdapter(h, items, recentCount);
        int allowedRecentCount = maxCountFeature.computeAdapterRecentLimit(h, items, recentCount, settings.clipboardMaxCount, settings.clipboardGroupLimit);
        if (allowedRecentCount < recentCount) {
            for (int i = recentCount; i > allowedRecentCount; i--) { items.remove(i); h.adapterNotifyItemRemovedMethod.invoke(receiver, i); }
            h.adapterRecentCountField.setInt(receiver, allowedRecentCount);
            h.adapterRefreshMethod.invoke(receiver);
        }
        restoreAdapterAfterStockLiveTrim(receiver, h, context, items, h.adapterRecentCountField.getInt(receiver), h.adapterPinnedVisibleCountField.getInt(receiver));
        scheduleVisibleOrderIndexRefresh(receiver);
        int curRecent = h.adapterRecentCountField.getInt(receiver), invocation = support.trimInvocationCount.incrementAndGet();
        support.logInfo(GboardClipboardRuntimeSupport.LOG_PREFIX + " trim#" + invocation
                + " stockVisibleMax=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_MAX_COUNT
                + ", stockGroupLimit=" + GboardClipboardRuntimeSupport.STOCK_CLIPBOARD_GROUP_LIMIT
                + ", stockPinnedVisibleCount=" + pinnedVisibleCount + ", stockRecentCount=" + recentCount
                + ", stockDistinctRecentGroups=" + stockGroupCount + ", overrideVisibleMax=" + settings.clipboardMaxCount
                + ", overrideGroupLimit=" + settings.clipboardGroupLimit + ", overrideRecentCount=" + curRecent
                + ", recentSample=" + support.describeClips(h, items, 1, curRecent + 1, 3));
    }

    private void bindClipboardMetadataLabel(Object receiver, Object holderObject, int position) throws Throwable {
        GboardClipboardRuntimeSupport.ReflectionHandles h = support.reflectionHandles(receiver.getClass().getClassLoader());
        if (holderObject == null || !h.clipItemViewHolderClass.isInstance(holderObject)) return;
        if (!(h.clipItemViewHolderTextField.get(holderObject) instanceof TextView textView)) return;
        List<Object> items = adapterItems(h, receiver);
        if (items == null || position < 0 || position >= items.size()) { clearCountdownBinding(textView, null); return; }
        Object clip = items.get(position);
        if (GboardClipboardRuntimeSupport.isHeaderOrNull(h, clip)) { clearCountdownBinding(textView, null); return; }
        long clipId = support.clipId(h, clip);
        clearCountdownBinding(textView, Long.valueOf(clipId));
        GboardClipboardRuntimeSupport.RuntimeSettings settings = support.runtimeSettings();
        sensitiveContentFeature.apply(h, textView, clip, settings);
        if (!settings.enabled) { previewLinesFeature.restoreStockMaxLines(textView); return; }
        previewLinesFeature.applyConfiguredMaxLines(textView, position, settings);
        int clipOrder = settings.showOrderIndex ? orderIndexFeature.computeClipOrder(h, items, clip, settings.clipboardOrderIndexMode) : -1;
        if (!settings.showExpiryCountdown && !settings.showCreationTime && clipOrder <= 0) return;
        CharSequence currentText = textView.getText();
        GboardClipboardRuntimeSupport.CountdownBinding binding = new GboardClipboardRuntimeSupport.CountdownBinding(
                this, support, h, textView, currentText == null ? "" : currentText.toString(), clipId,
                support.clipTimestamp(h, clip), support.isPinned(h, clip), support.isSpecial(h, clip), settings.clipboardTtlMs, clipOrder);
        support.activeCountdownByTextView.put(textView, binding);
        binding.watch(textView);
        updateClipboardMetadataLabel(binding);
        scheduleVisibleOrderIndexRefresh(receiver, textView);
        support.logLimited(support.countdownBindCount, 30, GboardClipboardRuntimeSupport.LOG_PREFIX + " bind position=" + position
                + ", id=" + clipId + ", order=" + clipOrder + ", ts=" + binding.clipTimestamp + ", pinned=" + binding.pinned
                + ", special=" + binding.special + ", label=" + formatMetadataLine(h, binding, settings));
    }

    private void updateClipboardMetadataLabel(GboardClipboardRuntimeSupport.CountdownBinding b) throws Throwable {
        TextView tv = b.textView();
        if (tv == null || b.disposed || support.activeCountdownByTextView.get(tv) != b) return;
        GboardClipboardRuntimeSupport.RuntimeSettings s = support.runtimeSettings();
        if (!s.enabled) { previewLinesFeature.restoreStockMaxLines(tv); clearCountdownBinding(tv); return; }
        previewLinesFeature.applyConfiguredMaxLines(tv, -1, s);
        if (!s.showExpiryCountdown && !s.showCreationTime && b.clipOrder <= 0) { clearCountdownBinding(tv); return; }
        String line = formatMetadataLine(b.handles, b, s);
        String rendered = (line == null || line.isEmpty()) ? b.originalText : (b.originalText.isEmpty() ? line : line + "\n" + b.originalText);
        b.renderedText = rendered;
        if (!TextUtils.equals(tv.getText(), rendered)) tv.setText(rendered);
        tv.removeCallbacks(b);
        if (countdownFeature.shouldContinueUpdates(b, s)) tv.postDelayed(b, GboardClipboardRuntimeSupport.COUNTDOWN_UPDATE_INTERVAL_MS);
    }

    private String formatMetadataLine(GboardClipboardRuntimeSupport.ReflectionHandles h, GboardClipboardRuntimeSupport.CountdownBinding b,
            GboardClipboardRuntimeSupport.RuntimeSettings s) throws Throwable {
        StringBuilder sb = new StringBuilder();
        appendToken(sb, orderIndexFeature.formatToken(b.clipOrder));
        if (s.showExpiryCountdown) appendToken(sb, countdownFeature.formatToken(h, b));
        if (s.showCreationTime) appendToken(sb, creationTimeFeature.formatToken(b.clipTimestamp));
        return sb.length() == 0 ? null : sb.toString();
    }

    private static void appendToken(StringBuilder sb, String token) {
        if (token == null || token.trim().isEmpty()) return;
        if (sb.length() > 0) sb.append('\n');
        sb.append('[').append(token).append(']');
    }

    private String stripMetadataPrefix(CharSequence currentText) {
        if (currentText == null) return "";
        String text = currentText.toString(); int start = 0; boolean consumed = false;
        while (start < text.length()) {
            int nl = text.indexOf('\n', start); String line = nl >= 0 ? text.substring(start, nl) : text.substring(start);
            if (!isMetadataLine(line)) break;
            consumed = true; if (nl < 0) return ""; start = nl + 1;
        }
        return consumed ? text.substring(start) : text;
    }

    private boolean isMetadataLine(String line) {
        if (line == null || line.trim().isEmpty()) return false;
        int i = 0;
        while (i < line.length()) {
            if (line.charAt(i) != '[') return false;
            int end = line.indexOf(']', i);
            if (end < 0 || !isMetadataToken(line.substring(i + 1, end))) return false;
            i = end + 1; if (i == line.length()) return true; if (line.charAt(i++) != ' ') return false;
        }
        return true;
    }

    private boolean isMetadataToken(String t) { return orderIndexFeature.isToken(t) || countdownFeature.isToken(t) || creationTimeFeature.isToken(t); }

    private void clearCountdownBinding(TextView tv) {
        GboardClipboardRuntimeSupport.CountdownBinding prev = support.activeCountdownByTextView.get(tv);
        if (prev == null) { WeakReference<GboardClipboardRuntimeSupport.CountdownBinding> d = support.detachedCountdownByTextView.get(tv); prev = d == null ? null : d.get(); }
        clearCountdownBinding(tv, prev == null ? null : Long.valueOf(prev.clipId));
    }

    private void clearCountdownBinding(TextView tv, Long nextClipId) {
        GboardClipboardRuntimeSupport.CountdownBinding prev = support.activeCountdownByTextView.remove(tv);
        WeakReference<GboardClipboardRuntimeSupport.CountdownBinding> det = support.detachedCountdownByTextView.remove(tv);
        if (prev == null && det != null) prev = det.get();
        if (prev != null) {
            prev.dispose(tv); CharSequence cur = tv.getText();
            if (nextClipId != null && prev.clipId == nextClipId && prev.renderedText != null && cur != null && cur.toString().contentEquals(prev.renderedText)) tv.setText(prev.originalText);
            return;
        }
        CharSequence cur = tv.getText(); String stripped = stripMetadataPrefix(cur);
        if (cur != null && !cur.toString().contentEquals(stripped)) tv.setText(stripped);
    }

    private void scheduleVisibleOrderIndexRefresh(Object receiver) {
        GboardClipboardRuntimeSupport.CountdownBinding b = firstActiveBinding();
        if (b != null) scheduleVisibleOrderIndexRefresh(receiver, b.textView());
    }

    private void scheduleVisibleOrderIndexRefresh(Object receiver, TextView anchor) {
        if (receiver == null || anchor == null) return;
        synchronized (support.orderIndexRefreshStateByAdapter) {
            GboardClipboardRuntimeSupport.OrderIndexRefreshState s = support.orderIndexRefreshStateByAdapter.get(receiver);
            if (s == null) support.orderIndexRefreshStateByAdapter.put(receiver, s = new GboardClipboardRuntimeSupport.OrderIndexRefreshState());
            if (s.scheduled) { s.rerunRequested = true; return; }
            s.scheduled = true;
        }
        anchor.post(() -> runVisibleOrderIndexRefresh(receiver));
    }

    private void runVisibleOrderIndexRefresh(Object receiver) {
        support.runSafely("refresh visible clipboard order indices", () -> {
            try {
                if (receiver == null) return;
                GboardClipboardRuntimeSupport.ReflectionHandles h = support.reflectionHandles(receiver.getClass().getClassLoader());
                refreshVisibleOrderIndices(h, adapterItems(h, receiver), support.runtimeSettings());
            } finally { finishVisibleOrderIndexRefresh(receiver); }
        });
    }

    private void finishVisibleOrderIndexRefresh(Object receiver) {
        TextView retryAnchor;
        synchronized (support.orderIndexRefreshStateByAdapter) {
            GboardClipboardRuntimeSupport.OrderIndexRefreshState s = support.orderIndexRefreshStateByAdapter.get(receiver);
            if (s == null) return;
            GboardClipboardRuntimeSupport.CountdownBinding b = s.rerunRequested ? firstActiveBinding() : null;
            retryAnchor = b == null ? null : b.textView();
            if (retryAnchor == null) { support.orderIndexRefreshStateByAdapter.remove(receiver); return; }
            s.rerunRequested = false;
        }
        retryAnchor.post(() -> runVisibleOrderIndexRefresh(receiver));
    }

    private void refreshVisibleOrderIndices(GboardClipboardRuntimeSupport.ReflectionHandles h, List<Object> items, GboardClipboardRuntimeSupport.RuntimeSettings settings) throws Throwable {
        if (items == null || settings == null || !settings.showOrderIndex) return;
        List<GboardClipboardRuntimeSupport.CountdownBinding> bindings;
        synchronized (support.activeCountdownByTextView) {
            if (support.activeCountdownByTextView.isEmpty()) return;
            bindings = new ArrayList<>(support.activeCountdownByTextView.values());
        }
        int visibleCount = 0; Map<Long, Integer> indicesById = new HashMap<>();
        for (Object item : items) if (!GboardClipboardRuntimeSupport.isHeaderOrNull(h, item)) indicesById.put(support.clipId(h, item), visibleCount++);
        boolean oldestFirst = GboardClipboardSettings.CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST.equals(settings.clipboardOrderIndexMode);
        for (GboardClipboardRuntimeSupport.CountdownBinding b : bindings) {
            if (b == null || b.handles != h) continue;
            Integer idx = indicesById.get(b.clipId);
            b.clipOrder = (idx == null || visibleCount <= 0) ? -1 : (oldestFirst ? visibleCount - idx : idx + 1);
            if (b.isVisible(b.textView())) updateClipboardMetadataLabel(b);
        }
    }

    private GboardClipboardRuntimeSupport.CountdownBinding firstActiveBinding() {
        synchronized (support.activeCountdownByTextView) {
            for (GboardClipboardRuntimeSupport.CountdownBinding b : support.activeCountdownByTextView.values()) if (b != null && b.textView() != null) return b;
        }
        return null;
    }

    private void restoreAdapterAfterStockLiveTrim(Object receiver, GboardClipboardRuntimeSupport.ReflectionHandles h, Context ctx,
            List<Object> items, int currentRecent, int currentPinned) throws Throwable {
        if (receiver == null || h == null || ctx == null || items == null) return;
        GboardClipboardRuntimeSupport.LoaderAssembly a = loaderHookAdapter.buildAssemblyForContext(h, ctx);
        if (a == null || !shouldRestoreAfterStockTrim(a.visibleRecentCount, currentRecent, a.visiblePinnedCount, currentPinned, a.result.size(), items.size())) return;
        items.clear(); items.addAll(a.result);
        h.adapterRecentCountField.setInt(receiver, a.visibleRecentCount);
        h.adapterPinnedVisibleCountField.setInt(receiver, a.visiblePinnedCount);
        h.adapterRefreshMethod.invoke(receiver);
        support.logInfo(GboardClipboardRuntimeSupport.LOG_PREFIX + " restore-live-trim recentCount=" + currentRecent + " -> " + a.visibleRecentCount
                + ", pinnedVisibleCount=" + currentPinned + " -> " + a.visiblePinnedCount + ", itemCount=" + items.size());
    }

    static boolean shouldRestoreAfterStockTrim(int expectedRecent, int currentRecent, int expectedPinned, int currentPinned, int expectedSize, int currentSize) {
        return expectedRecent != currentRecent || expectedPinned != currentPinned || expectedSize != currentSize;
    }

    private int distinctTimestampCountForAdapter(GboardClipboardRuntimeSupport.ReflectionHandles h, List<Object> items, int recentCount) throws Throwable {
        Set<Long> values = new HashSet<>();
        for (int i = 1; i <= recentCount && i < items.size(); i++) values.add(support.clipTimestamp(h, items.get(i)));
        return values.size();
    }

    @SuppressWarnings("unchecked")
    private List<Object> adapterItems(GboardClipboardRuntimeSupport.ReflectionHandles h, Object r) throws Throwable { return (List<Object>) h.adapterItemsField.get(r); }
}
