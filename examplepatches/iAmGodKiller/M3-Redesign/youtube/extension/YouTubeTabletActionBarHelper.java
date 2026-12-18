package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.Nullable;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.MessageLite;
import com.google.protobuf.WireFormat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Runtime hooks allowing Morphe's "Video action bar layout" setting (including single-row
 * Minimal icons and Classic one-row) to work natively on tablets without spoofing
 * ClientInfo.clientFormFactor or altering the tablet Up Next / More videos right column.
 *
 * On native tablets (LARGE_FORM_FACTOR), YouTube returns SlimVideoMetadataSectionRenderer with
 * two separate action rows: compact_channel_bar.e and video_action_bar.e. When Minimal or
 * Classic one-row is selected, this helper merges those two native rows into a single-row
 * compactify_video_action_bar.e element (LAYOUT_STYLE_CLASSIC), which Morphe's own
 * RestoreOldVideoActionBarPatch.setVideoActionBarLayout() then styles into Minimal icons or
 * Classic one-row with full button-icon restoration and action-button filter support.
 *
 * When disabled, every injection point immediately returns the original value untouched.
 */
@SuppressWarnings("unused")
public final class YouTubeTabletActionBarHelper {

    private static final String LAYOUT_MINIMAL = "MINIMAL";
    private static final String LAYOUT_CLASSIC = "CLASSIC";

    private static final String COMPACTIFY_TEMPLATE_PREFIX = "compactify_video_action_bar.e";
    private static final String COMPACTIFY_TEMPLATE_JS_SUFFIX = "-js";
    private static final String BUNDLED_TEMPLATES_FOLDER = "mainapp_filegroup/_srs_resources_eml_bundle";
    private static final Pattern BUNDLED_COMPACTIFY_PATTERN =
            Pattern.compile("compactify_video_action_bar\\.e(?:ml)?(-[a-z]+)?_[0-9a-f]+");
    private static final String ELEMENTS_CACHE_METADATA_FILE = "ElementsResourceCacheMetadata";
    private static final long CACHE_LOOKUP_INTERVAL_MS = 60_000L;
    private static final long CACHE_RETRY_INTERVAL_MS = 5_000L;

    // Proto field numbers from NextResponse / FeedCardLayout schemas.
    private static final int FIELD_SLIM_VIDEO_METADATA_SECTION = 216561405;
    private static final int FIELD_TERTIARY_CONTENTS = 1;
    private static final int FIELD_ELEMENT_RENDERER = 153515154;
    private static final int FIELD_NEW_ELEMENT = 172660663;

    private static final int FIELD_ELEMENT_TYPE = 1;
    private static final int FIELD_ELEMENT_PROPERTIES = 2;
    private static final int FIELD_IDENTIFIER_PROPERTIES = 183314536;
    private static final int FIELD_IDENTIFIER = 1;

    private static final int FIELD_COMPONENT_TYPE = 168777401;
    private static final int FIELD_TEMPLATE_CONFIG = 3;
    private static final int FIELD_URI_TEMPLATE_CONFIG = 172035250;
    private static final int FIELD_TEMPLATE_URI = 1;
    private static final int FIELD_ELEMENT_MODEL = 5;
    private static final int FIELD_SUBSCRIPTION_CONFIG = 6;

    private static final int FIELD_MODEL_COMPACT_CHANNEL_BAR = 391108665;
    private static final int FIELD_MODEL_VIDEO_ACTION_BAR = 389155117;
    private static final int FIELD_MODEL_LOCKUP = 413471385;

    private static final int FIELD_CHANNEL_BAR_CONTEXT = 2;
    private static final int FIELD_CHANNEL_BAR_VIEW_MODEL_HOLDER = 9;
    private static final int FIELD_CHANNEL_BAR_VIEW_MODEL = 1107;
    private static final int FIELD_CHANNEL_BAR_STYLE = 26;
    private static final int COMPACT_CHANNEL_BAR_STYLE = 1;

    private static final int FIELD_ACTION_BAR_DATA = 17;
    private static final int FIELD_ACTION_BAR_DATA_ACTIONS = 1;

    private static final int FIELD_LOCKUP_VIEW_MODEL_HOLDER = 1;
    private static final int FIELD_LOCKUP_CONTEXT = 3;
    private static final int LOCKUP_THEME_RESULT_FIELD = 4;
    private static final int LOCKUP_ENVIRONMENT_RESULT_FIELD = 5;
    private static final int LOCKUP_CAPABILITIES_RESULT_FIELD = 6;

    private static final int FIELD_VIDEO_ACTION_BAR_VIEW_MODEL = 2185;
    private static final int FIELD_ACTION_BAR_VM_ACTIONS = 1;
    private static final int FIELD_ACTION_BAR_VM_LAYOUT_STYLE = 3;
    private static final int FIELD_ACTION_BAR_VM_LAYOUT_CONFIG = 4;
    private static final int LAYOUT_STYLE_CLASSIC = 4;

    private static final int FIELD_ACTION_BAR_ITEM_CONTENT = 10;
    private static final int FIELD_ACTION_BAR_CONTENT_SUBSCRIBE = 1107;

    private static final int FIELD_SUB_ENV = 212323971;
    private static final int FIELD_SUB_THEME = 386334485;
    private static final int FIELD_SUB_CAPABILITIES = 386334486;
    private static final int FIELD_SUB_ENV_MODEL = 1;
    private static final int FIELD_SUB_ENV_RESULT = 2;
    private static final int FIELD_SUB_MAPPING = 1;
    private static final int FIELD_SUB_MODEL = 2;
    private static final int FIELD_SUB_MAPPING_RESULT = 2;

    @Nullable
    private static volatile String cachedCompactifyUri;
    private static volatile long lastCacheLookupMs;
    @Nullable
    private static volatile String bundledCompactifyUri;
    private static volatile boolean bundledCompactifySearched;
    private static volatile String lastDebugSignature = "";

    private YouTubeTabletActionBarHelper() {
    }

    private static void logDebugOnce(String signature, String message) {
        if (!signature.equals(lastDebugSignature)) {
            lastDebugSignature = signature;
            Logger.printDebug(() -> "[TabletActionBar] " + message);
        }
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Tablet video action bar layout".
     */
    public static void onTabletActionBarEnabled(@Nullable Activity activity) {
        onTabletActionBarEnabled(activity, 0);
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) with bitmask of matched hooks:
     * bit 1 = FIX_VIDEO_ACTION_BAR, bit 2 = isTablet, bit 4 = getTwoRowsSection.
     */
    public static void onTabletActionBarEnabled(@Nullable Activity activity, int hookFlags) {
        YouTubeAddonSettings.ensureRegisteredAndListening();
        try {
            Logger.printDebug(() -> "[TabletActionBar] Hooked MainActivity.onCreate enabled="
                    + YouTubeAddonSettings.TABLET_ACTION_BAR_ENABLED.get()
                    + " isTablet=" + Utils.isTablet()
                    + " hookFlags=0x" + Integer.toHexString(hookFlags)
                    + " (fixFlag=" + ((hookFlags & 1) != 0)
                    + ", isTabletHook=" + ((hookFlags & 2) != 0)
                    + ", twoRowsHook=" + ((hookFlags & 4) != 0) + ")");
        } catch (Exception ex) {
            Logger.printException(() -> "[TabletActionBar] onTabletActionBarEnabled failure", ex);
        }
    }

    /**
     * Injection point in RestoreOldVideoActionBarPatch.&lt;clinit&gt;() right after Utils.isTablet().
     * Returns false on tablets when enabled so LAYOUT reads the user's selected Video action bar layout.
     */
    public static boolean overrideIsTabletForActionBar(boolean isTablet) {
        try {
            if (!YouTubeAddonSettings.TABLET_ACTION_BAR_ENABLED.get()) {
                return isTablet;
            }
            Logger.printDebug(() -> "TabletActionBar overrideIsTabletForActionBar " + isTablet + " -> false");
            return false;
        } catch (Exception ex) {
            Logger.printException(() -> "overrideIsTabletForActionBar failure", ex);
            return isTablet;
        }
    }

    /**
     * Injection point in RestoreOldVideoActionBarPatch.&lt;clinit&gt;() right before storing
     * FIX_VIDEO_ACTION_BAR. Keeps FIX_VIDEO_ACTION_BAR false on tablets so Morphe never overrides
     * X-Youtube-Cold-Config-Data or reverts the modern 'More videos' overlay on tablets.
     */
    public static boolean overrideFixVideoActionBar(boolean original) {
        try {
            if (!YouTubeAddonSettings.TABLET_ACTION_BAR_ENABLED.get()) {
                return original;
            }
            if (Utils.isTablet()) {
                Logger.printDebug(() -> "TabletActionBar overrideFixVideoActionBar " + original + " -> false");
                return false;
            }
            return original;
        } catch (Exception ex) {
            Logger.printException(() -> "overrideFixVideoActionBar failure", ex);
            return original;
        }
    }

    /**
     * Injection point at the start of RestoreOldVideoActionBarPatch.getTwoRowsSection().
     * On tablets, when Minimal or Classic one-row is selected, merges the native two-row
     * compact_channel_bar.e + video_action_bar.e elements inside SlimVideoMetadataSectionRenderer
     * into a single compactify_video_action_bar.e element. Returns null for Default, Classic Two-Rows,
     * phones, disabled setting, or any non-matching section so native behavior stays intact.
     */
    @Nullable
    public static byte[] maybeConvertTabletSection(@Nullable MessageLite section, @Nullable Enum<?> layout) {
        try {
            if (!YouTubeAddonSettings.TABLET_ACTION_BAR_ENABLED.get()) {
                return null;
            }
            if (section == null || layout == null || !Utils.isTablet()) {
                return null;
            }
            String layoutName = layout.name();
            if (!LAYOUT_MINIMAL.equals(layoutName) && !LAYOUT_CLASSIC.equals(layoutName)) {
                logDebugOnce("skip_layout_" + layoutName,
                        "Skipped tablet merge for layout=" + layoutName + " (native behavior kept)");
                return null;
            }

            byte[] sectionBytes;
            try {
                sectionBytes = section.toByteArray();
            } catch (RuntimeException ex) {
                Logger.printDebug(() -> "[TabletActionBar] section cannot be serialized", ex);
                return null;
            }
            if (sectionBytes == null || sectionBytes.length == 0) {
                logDebugOnce("skip_empty_section", "Skipped empty section bytes for layout=" + layoutName);
                return null;
            }

            byte[] slimSectionBytes = findLengthDelimitedField(sectionBytes, FIELD_SLIM_VIDEO_METADATA_SECTION);
            if (slimSectionBytes == null) {
                logDebugOnce("skip_no_slim_" + layoutName + "_" + sectionBytes.length,
                        "No SlimVideoMetadataSectionRenderer (" + FIELD_SLIM_VIDEO_METADATA_SECTION
                                + ") in section bytesLen=" + sectionBytes.length
                                + " topFields=" + describeFieldNumbers(sectionBytes));
                return null;
            }

            String compactifyUri = resolveCompactifyTemplateUri();
            if (compactifyUri == null) {
                logDebugOnce("skip_no_uri_" + layoutName,
                        "compactify_video_action_bar template URI unavailable; keeping native tablet rows");
                return null;
            }

            byte[] mergedSlimBytes = mergeTabletMetadataRows(slimSectionBytes, compactifyUri);
            if (mergedSlimBytes == null) {
                return null;
            }

            logDebugOnce("merged_" + compactifyUri + "_" + layoutName,
                    "Merged tablet rows into " + compactifyUri + " for layout=" + layoutName);
            return replaceLengthDelimitedField(sectionBytes, FIELD_SLIM_VIDEO_METADATA_SECTION, mergedSlimBytes);
        } catch (Exception ex) {
            Logger.printException(() -> "maybeConvertTabletSection failure", ex);
            return null;
        }
    }

    @Nullable
    private static byte[] mergeTabletMetadataRows(byte[] slimSectionBytes, String compactifyUri) throws IOException {
        List<RawField> fields = readFields(slimSectionBytes);
        int channelFieldIndex = -1;
        int actionBarFieldIndex = -1;

        byte[] channelContextBytes = null;
        byte[] channelViewModelBytes = null;
        byte[] channelSubscriptionConfigBytes = null;

        byte[] actionBarElementBytes = null;
        byte[] actionBarElementRendererBytes = null;
        byte[] actionBarSubscriptionConfigBytes = null;
        List<byte[]> actionItems = null;

        StringBuilder seenElements = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            RawField field = fields.get(i);
            if (field.number != FIELD_TERTIARY_CONTENTS || field.wireType != WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                continue;
            }
            byte[] elementRendererBytes = findLengthDelimitedField(field.bytesValue, FIELD_ELEMENT_RENDERER);
            if (elementRendererBytes == null) {
                continue;
            }
            byte[] elementBytes = findLengthDelimitedField(elementRendererBytes, FIELD_NEW_ELEMENT);
            if (elementBytes == null) {
                continue;
            }
            byte[] elementTypeBytes = findLengthDelimitedField(elementBytes, FIELD_ELEMENT_TYPE);
            if (elementTypeBytes == null) {
                continue;
            }
            byte[] componentTypeBytes = findLengthDelimitedField(elementTypeBytes, FIELD_COMPONENT_TYPE);
            if (componentTypeBytes == null) {
                continue;
            }
            byte[] modelBytes = findLengthDelimitedField(componentTypeBytes, FIELD_ELEMENT_MODEL);
            if (modelBytes == null) {
                continue;
            }

            String elementUri = extractTemplateUri(componentTypeBytes);
            if (seenElements.length() > 0) seenElements.append(", ");
            seenElements.append(i).append(':')
                    .append(elementUri != null ? elementUri : "no-uri")
                    .append('{').append(describeFieldNumbers(modelBytes)).append('}');

            if (findLengthDelimitedField(modelBytes, FIELD_MODEL_LOCKUP) != null) {
                if (elementUri != null && elementUri.contains(COMPACTIFY_TEMPLATE_PREFIX)) {
                    // Already a single-row compactify_video_action_bar.e element.
                    logDebugOnce("already_compactify_" + elementUri,
                            "Section already uses " + elementUri + "; no tablet merge needed");
                    return null;
                }
            }

            byte[] compactChannelModelBytes = findLengthDelimitedField(modelBytes, FIELD_MODEL_COMPACT_CHANNEL_BAR);
            if (compactChannelModelBytes != null && channelFieldIndex < 0) {
                byte[] holderBytes = findLengthDelimitedField(compactChannelModelBytes, FIELD_CHANNEL_BAR_VIEW_MODEL_HOLDER);
                byte[] vmBytes = holderBytes != null
                        ? findLengthDelimitedField(holderBytes, FIELD_CHANNEL_BAR_VIEW_MODEL)
                        : null;
                if (vmBytes != null && vmBytes.length > 0) {
                    channelFieldIndex = i;
                    channelViewModelBytes = vmBytes;
                    channelContextBytes = findLengthDelimitedField(compactChannelModelBytes, FIELD_CHANNEL_BAR_CONTEXT);
                    channelSubscriptionConfigBytes = findLengthDelimitedField(componentTypeBytes, FIELD_SUBSCRIPTION_CONFIG);
                } else {
                    logDebugOnce("bad_channel_model_" + i,
                            "compact_channel_bar matched at idx=" + i
                                    + " but missing vmBytes channelFields=" + describeFieldNumbers(compactChannelModelBytes)
                                    + " holderFields=" + (holderBytes != null ? describeFieldNumbers(holderBytes) : "null"));
                }
                continue;
            }

            byte[] videoActionBarModelBytes = findLengthDelimitedField(modelBytes, FIELD_MODEL_VIDEO_ACTION_BAR);
            if (videoActionBarModelBytes != null && actionBarFieldIndex < 0) {
                String[] matchedPath = new String[1];
                List<byte[]> items = extractVideoActionBarItems(videoActionBarModelBytes, matchedPath);
                if (!items.isEmpty()) {
                    actionBarFieldIndex = i;
                    actionItems = items;
                    actionBarElementBytes = elementBytes;
                    actionBarElementRendererBytes = elementRendererBytes;
                    actionBarSubscriptionConfigBytes = findLengthDelimitedField(componentTypeBytes, FIELD_SUBSCRIPTION_CONFIG);
                    final int itemCount = items.size();
                    final String itemPath = matchedPath[0] != null ? matchedPath[0] : "unknown";
                    logDebugOnce("action_items_ok_" + i + "_" + itemPath + "_" + itemCount,
                            "Extracted " + itemCount + " action items from video_action_bar idx=" + i
                                    + " path=" + itemPath);
                } else {
                    logDebugOnce("bad_action_model_" + i,
                            "video_action_bar matched at idx=" + i
                                    + " but no ActionBarItems found; nestedModel="
                                    + describeNestedProto(videoActionBarModelBytes, 2));
                }
            }
        }

        if (channelFieldIndex < 0 || actionBarFieldIndex < 0
                || channelViewModelBytes == null || actionItems == null
                || actionBarElementBytes == null || actionBarElementRendererBytes == null) {
            final String summary = seenElements.toString();
            logDebugOnce("missing_rows_" + channelFieldIndex + "_" + actionBarFieldIndex + "_" + fields.size(),
                    "Unable to merge tablet rows channelIdx=" + channelFieldIndex
                            + " actionBarIdx=" + actionBarFieldIndex
                            + " slimFieldCount=" + fields.size()
                            + " elements=[" + summary + "]");
            return null;
        }

        byte[] compactChannelVmBytes = setVarintField(
                channelViewModelBytes,
                FIELD_CHANNEL_BAR_STYLE,
                COMPACT_CHANNEL_BAR_STYLE
        );

        byte[] subscribeContentBytes = encodeSingleLengthDelimited(
                FIELD_ACTION_BAR_CONTENT_SUBSCRIBE,
                compactChannelVmBytes
        );
        byte[] subscribeActionItemBytes = encodeSingleLengthDelimited(
                FIELD_ACTION_BAR_ITEM_CONTENT,
                subscribeContentBytes
        );

        // Build VideoActionBarViewModel (layoutStyle = LAYOUT_STYLE_CLASSIC = 4).
        ByteArrayOutputStream actionBarVmOut = new ByteArrayOutputStream();
        CodedOutputStream actionBarVmCos = CodedOutputStream.newInstance(actionBarVmOut);
        actionBarVmCos.writeByteArray(FIELD_ACTION_BAR_VM_ACTIONS, subscribeActionItemBytes);
        for (int i = 0; i < actionItems.size(); i++) {
            byte[] itemBytes = actionItems.get(i);
            byte[] contentBytes = findLengthDelimitedField(itemBytes, FIELD_ACTION_BAR_ITEM_CONTENT);
            if (contentBytes != null
                    && findLengthDelimitedField(contentBytes, FIELD_ACTION_BAR_CONTENT_SUBSCRIBE) != null) {
                continue;
            }
            actionBarVmCos.writeByteArray(FIELD_ACTION_BAR_VM_ACTIONS, itemBytes);
        }
        actionBarVmCos.writeInt32(FIELD_ACTION_BAR_VM_LAYOUT_STYLE, LAYOUT_STYLE_CLASSIC);
        actionBarVmCos.writeByteArray(FIELD_ACTION_BAR_VM_LAYOUT_CONFIG, new byte[0]);
        actionBarVmCos.flush();

        byte[] lockupViewModelHolderBytes = encodeSingleLengthDelimited(
                FIELD_VIDEO_ACTION_BAR_VIEW_MODEL,
                actionBarVmOut.toByteArray()
        );

        ByteArrayOutputStream lockupModelOut = new ByteArrayOutputStream();
        CodedOutputStream lockupModelCos = CodedOutputStream.newInstance(lockupModelOut);
        lockupModelCos.writeByteArray(FIELD_LOCKUP_VIEW_MODEL_HOLDER, lockupViewModelHolderBytes);
        if (channelContextBytes != null && channelContextBytes.length > 0) {
            lockupModelCos.writeByteArray(FIELD_LOCKUP_CONTEXT, channelContextBytes);
        }
        lockupModelCos.flush();

        byte[] uriTemplateConfigBytes = encodeSingleString(FIELD_TEMPLATE_URI, compactifyUri);
        byte[] templateConfigBytes = encodeSingleLengthDelimited(FIELD_URI_TEMPLATE_CONFIG, uriTemplateConfigBytes);
        byte[] elementModelBytes = encodeSingleLengthDelimited(FIELD_MODEL_LOCKUP, lockupModelOut.toByteArray());
        byte[] sourceSubConfig = channelSubscriptionConfigBytes != null
                ? channelSubscriptionConfigBytes
                : actionBarSubscriptionConfigBytes;
        byte[] remappedSubConfig = remapSubscriptionConfigForLockup(sourceSubConfig);

        ByteArrayOutputStream componentTypeOut = new ByteArrayOutputStream();
        CodedOutputStream componentTypeCos = CodedOutputStream.newInstance(componentTypeOut);
        componentTypeCos.writeByteArray(FIELD_TEMPLATE_CONFIG, templateConfigBytes);
        componentTypeCos.writeByteArray(FIELD_ELEMENT_MODEL, elementModelBytes);
        componentTypeCos.writeByteArray(FIELD_SUBSCRIPTION_CONFIG, remappedSubConfig);
        componentTypeCos.flush();

        byte[] oldElementTypeBytes = findLengthDelimitedField(actionBarElementBytes, FIELD_ELEMENT_TYPE);
        byte[] newElementTypeBytes = oldElementTypeBytes != null
                ? replaceLengthDelimitedField(oldElementTypeBytes, FIELD_COMPONENT_TYPE, componentTypeOut.toByteArray())
                : encodeSingleLengthDelimited(FIELD_COMPONENT_TYPE, componentTypeOut.toByteArray());

        byte[] oldPropsBytes = findLengthDelimitedField(actionBarElementBytes, FIELD_ELEMENT_PROPERTIES);
        byte[] newPropsBytes = updateElementIdentifierProperties(oldPropsBytes, compactifyUri);

        byte[] mergedElementBytes = replaceLengthDelimitedField(
                actionBarElementBytes,
                FIELD_ELEMENT_TYPE,
                newElementTypeBytes
        );
        mergedElementBytes = replaceLengthDelimitedField(
                mergedElementBytes,
                FIELD_ELEMENT_PROPERTIES,
                newPropsBytes
        );

        byte[] mergedElementRendererBytes = replaceLengthDelimitedField(
                actionBarElementRendererBytes,
                FIELD_NEW_ELEMENT,
                mergedElementBytes
        );
        byte[] mergedTertiaryBytes = replaceLengthDelimitedField(
                fields.get(actionBarFieldIndex).bytesValue,
                FIELD_ELEMENT_RENDERER,
                mergedElementRendererBytes
        );

        // Emit merged row at the earlier of the two original row indices and drop the second row.
        final int insertIndex = Math.min(channelFieldIndex, actionBarFieldIndex);
        final int dropIndex = Math.max(channelFieldIndex, actionBarFieldIndex);

        ByteArrayOutputStream slimOut = new ByteArrayOutputStream();
        CodedOutputStream slimCos = CodedOutputStream.newInstance(slimOut);
        for (int i = 0; i < fields.size(); i++) {
            if (i == dropIndex) {
                continue;
            }
            if (i == insertIndex) {
                slimCos.writeByteArray(FIELD_TERTIARY_CONTENTS, mergedTertiaryBytes);
            } else {
                writeRawField(slimCos, fields.get(i));
            }
        }
        slimCos.flush();
        return slimOut.toByteArray();
    }

    private static byte[] remapSubscriptionConfigForLockup(@Nullable byte[] sourceConfigBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CodedOutputStream cos = CodedOutputStream.newInstance(out);

        // Always provide EnvironmentSubscriptionConfig pointing to LockupModel.environment (field 5).
        ByteArrayOutputStream envOut = new ByteArrayOutputStream();
        CodedOutputStream envCos = CodedOutputStream.newInstance(envOut);
        envCos.writeInt32(FIELD_SUB_ENV_MODEL, FIELD_MODEL_LOCKUP);
        envCos.writeInt32(FIELD_SUB_ENV_RESULT, LOCKUP_ENVIRONMENT_RESULT_FIELD);
        envCos.flush();
        cos.writeByteArray(FIELD_SUB_ENV, envOut.toByteArray());

        if (sourceConfigBytes != null) {
            byte[] themeSub = findLengthDelimitedField(sourceConfigBytes, FIELD_SUB_THEME);
            if (themeSub != null) {
                byte[] remappedTheme = remapMappingSubscription(
                        themeSub,
                        FIELD_MODEL_LOCKUP,
                        LOCKUP_THEME_RESULT_FIELD
                );
                cos.writeByteArray(FIELD_SUB_THEME, remappedTheme);
            }

            byte[] capSub = findLengthDelimitedField(sourceConfigBytes, FIELD_SUB_CAPABILITIES);
            if (capSub != null) {
                byte[] remappedCap = remapMappingSubscription(
                        capSub,
                        FIELD_MODEL_LOCKUP,
                        LOCKUP_CAPABILITIES_RESULT_FIELD
                );
                cos.writeByteArray(FIELD_SUB_CAPABILITIES, remappedCap);
            }
        }

        cos.flush();
        return out.toByteArray();
    }

    // -------------------------------------------------------------------------
    // Resilient ActionBarItem extraction across schema revisions
    // -------------------------------------------------------------------------

    private static List<byte[]> extractVideoActionBarItems(
            byte[] videoActionBarModelBytes,
            String[] matchedPathOut
    ) throws IOException {
        byte[] legacyDataBytes = findLengthDelimitedField(videoActionBarModelBytes, FIELD_ACTION_BAR_DATA);
        if (legacyDataBytes != null) {
            List<byte[]> legacyItems = findAllLengthDelimitedFields(legacyDataBytes, FIELD_ACTION_BAR_DATA_ACTIONS);
            if (!legacyItems.isEmpty()) {
                matchedPathOut[0] = "17->1";
                return legacyItems;
            }
        }
        List<byte[]> multi = findActionBarItemsRecursive(videoActionBarModelBytes, 0, "model", 3, 2, matchedPathOut);
        if (!multi.isEmpty()) {
            return multi;
        }
        return findActionBarItemsRecursive(videoActionBarModelBytes, 0, "model", 3, 1, matchedPathOut);
    }

    private static List<byte[]> findActionBarItemsRecursive(
            byte[] msgBytes,
            int depth,
            String path,
            int maxDepth,
            int minMatchCount,
            String[] matchedPathOut
    ) {
        if (depth > maxDepth || msgBytes == null || msgBytes.length < 4) {
            return java.util.Collections.emptyList();
        }
        List<RawField> raw = tryReadProtoFields(msgBytes);
        if (raw == null || raw.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        Map<Integer, List<byte[]>> byField = new LinkedHashMap<>();
        for (int i = 0; i < raw.size(); i++) {
            RawField f = raw.get(i);
            if (f.wireType == WireFormat.WIRETYPE_LENGTH_DELIMITED && f.bytesValue != null && f.bytesValue.length >= 4) {
                byField.computeIfAbsent(f.number, k -> new ArrayList<>()).add(f.bytesValue);
            }
        }

        for (Map.Entry<Integer, List<byte[]>> entry : byField.entrySet()) {
            List<byte[]> values = entry.getValue();
            if (values.size() < minMatchCount) {
                continue;
            }
            List<byte[]> matchingItems = new ArrayList<>(values.size());
            for (int i = 0; i < values.size(); i++) {
                byte[] candidate = values.get(i);
                if (isActionBarItemCandidate(candidate)) {
                    matchingItems.add(candidate);
                }
            }
            if (matchingItems.size() >= minMatchCount && matchingItems.size() * 2 >= values.size()) {
                matchedPathOut[0] = path + "->" + entry.getKey();
                return matchingItems;
            }
        }

        if (depth < maxDepth) {
            for (Map.Entry<Integer, List<byte[]>> entry : byField.entrySet()) {
                List<byte[]> values = entry.getValue();
                String childPath = path + "->" + entry.getKey();
                for (int i = 0; i < values.size(); i++) {
                    List<byte[]> nested = findActionBarItemsRecursive(
                            values.get(i),
                            depth + 1,
                            values.size() > 1 ? (childPath + "[" + i + "]") : childPath,
                            maxDepth,
                            minMatchCount,
                            matchedPathOut
                    );
                    if (!nested.isEmpty()) {
                        return nested;
                    }
                }
            }
        }
        return java.util.Collections.emptyList();
    }

    private static boolean isActionBarItemCandidate(byte[] candidateBytes) {
        List<RawField> fields = tryReadProtoFields(candidateBytes);
        if (fields == null || fields.isEmpty() || fields.size() > 12) {
            return false;
        }
        for (int i = 0; i < fields.size(); i++) {
            RawField f = fields.get(i);
            if (f.number == FIELD_ACTION_BAR_ITEM_CONTENT
                    && f.wireType == WireFormat.WIRETYPE_LENGTH_DELIMITED
                    && f.bytesValue != null
                    && f.bytesValue.length >= 2) {
                List<RawField> contentFields = tryReadProtoFields(f.bytesValue);
                return contentFields != null && !contentFields.isEmpty();
            }
        }
        return false;
    }

    @Nullable
    private static List<RawField> tryReadProtoFields(byte[] data) {
        try {
            List<RawField> fields = readFields(data);
            for (int i = 0; i < fields.size(); i++) {
                int num = fields.get(i).number;
                if (num <= 0 || num > 600_000_000) {
                    return null;
                }
            }
            return fields;
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    private static String describeNestedProto(byte[] data, int maxDepth) {
        StringBuilder sb = new StringBuilder();
        describeNestedProtoRec(data, 0, maxDepth, sb);
        return sb.toString();
    }

    private static void describeNestedProtoRec(byte[] data, int depth, int maxDepth, StringBuilder sb) {
        if (sb.length() >= 360) {
            return;
        }
        List<RawField> raw = tryReadProtoFields(data);
        if (raw == null) {
            sb.append(isLikelyAsciiText(data) ? "str(" + data.length + ")" : "bytes(" + data.length + ")");
            return;
        }
        sb.append('{');
        int limit = Math.min(raw.size(), 10);
        for (int i = 0; i < limit; i++) {
            if (sb.length() >= 355) {
                sb.append("...");
                break;
            }
            if (i > 0) sb.append(',');
            RawField f = raw.get(i);
            sb.append(f.number).append(':').append(f.wireType);
            if (depth < maxDepth
                    && f.wireType == WireFormat.WIRETYPE_LENGTH_DELIMITED
                    && f.bytesValue != null
                    && f.bytesValue.length >= 2) {
                describeNestedProtoRec(f.bytesValue, depth + 1, maxDepth, sb);
            }
        }
        if (raw.size() > limit && sb.length() < 355) {
            sb.append(",+").append(raw.size() - limit);
        }
        sb.append('}');
    }

    private static boolean isLikelyAsciiText(byte[] data) {
        if (data.length == 0) return false;
        int check = Math.min(data.length, 32);
        for (int i = 0; i < check; i++) {
            int b = data[i] & 0xFF;
            if (b < 0x20 || b > 0x7E) {
                return false;
            }
        }
        return true;
    }

    private static byte[] remapMappingSubscription(byte[] subBytes, int modelField, int resultField) throws IOException {
        byte[] mappingBytes = findLengthDelimitedField(subBytes, FIELD_SUB_MAPPING);
        byte[] updated = setVarintField(subBytes, FIELD_SUB_MODEL, modelField);
        if (mappingBytes != null) {
            byte[] updatedMapping = setVarintField(mappingBytes, FIELD_SUB_MAPPING_RESULT, resultField);
            updated = replaceLengthDelimitedField(updated, FIELD_SUB_MAPPING, updatedMapping);
        }
        return updated;
    }

    private static byte[] updateElementIdentifierProperties(@Nullable byte[] propsBytes, String uri) throws IOException {
        byte[] idPropsBytes = propsBytes != null
                ? findLengthDelimitedField(propsBytes, FIELD_IDENTIFIER_PROPERTIES)
                : null;
        byte[] updatedIdProps = idPropsBytes != null
                ? replaceLengthDelimitedField(idPropsBytes, FIELD_IDENTIFIER, uri.getBytes(StandardCharsets.UTF_8))
                : encodeSingleString(FIELD_IDENTIFIER, uri);
        return propsBytes != null
                ? replaceLengthDelimitedField(propsBytes, FIELD_IDENTIFIER_PROPERTIES, updatedIdProps)
                : encodeSingleLengthDelimited(FIELD_IDENTIFIER_PROPERTIES, updatedIdProps);
    }

    @Nullable
    private static String extractTemplateUri(byte[] componentTypeBytes) throws IOException {
        byte[] templateConfig = findLengthDelimitedField(componentTypeBytes, FIELD_TEMPLATE_CONFIG);
        if (templateConfig == null) {
            return null;
        }
        byte[] uriConfig = findLengthDelimitedField(templateConfig, FIELD_URI_TEMPLATE_CONFIG);
        if (uriConfig == null) {
            return null;
        }
        byte[] uriBytes = findLengthDelimitedField(uriConfig, FIELD_TEMPLATE_URI);
        return uriBytes != null ? new String(uriBytes, StandardCharsets.UTF_8) : null;
    }

    /**
     * Resolves the active URI of compactify_video_action_bar.e from YouTube's
     * ElementsResourceCacheMetadata first, falling back to the APK's bundled template assets.
     */
    @Nullable
    private static String resolveCompactifyTemplateUri() {
        final long now = System.currentTimeMillis();
        final long interval = cachedCompactifyUri == null ? CACHE_RETRY_INTERVAL_MS : CACHE_LOOKUP_INTERVAL_MS;
        if (now - lastCacheLookupMs > interval) {
            lastCacheLookupMs = now;
            String fromCache = lookupCompactifyUriInCache();
            if (fromCache != null) {
                cachedCompactifyUri = fromCache;
            }
        }
        String uri = cachedCompactifyUri;
        if (uri != null) {
            return uri;
        }
        String bundled = getBundledCompactifyUri();
        if (bundled == null) {
            logDebugOnce("no_bundled_uri", "No compactify_video_action_bar template found in cache or bundled assets");
        }
        return bundled;
    }

    @Nullable
    private static String lookupCompactifyUriInCache() {
        try {
            Context context = Utils.getContext();
            if (context == null) {
                return null;
            }
            File metadata = new File(context.getFilesDir(), ELEMENTS_CACHE_METADATA_FILE);
            if (!metadata.isFile()) {
                return null;
            }
            byte[] fileBytes = Files.readAllBytes(metadata.toPath());
            List<String> primary = new ArrayList<>();
            List<String> fallbackJs = new ArrayList<>();

            CodedInputStream input = CodedInputStream.newInstance(fileBytes);
            while (!input.isAtEnd()) {
                final int tag = input.readTag();
                if (tag == 0) {
                    break;
                }
                if (WireFormat.getTagWireType(tag) != WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                    input.skipField(tag);
                    continue;
                }
                CodedInputStream entry = CodedInputStream.newInstance(input.readByteArray());
                while (!entry.isAtEnd()) {
                    final int entryTag = entry.readTag();
                    if (entryTag == 0) {
                        break;
                    }
                    if (WireFormat.getTagFieldNumber(entryTag) == 1
                            && WireFormat.getTagWireType(entryTag) == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                        String key = entry.readString();
                        if (key.startsWith(COMPACTIFY_TEMPLATE_PREFIX)) {
                            if (key.contains(COMPACTIFY_TEMPLATE_JS_SUFFIX)) {
                                fallbackJs.add(key);
                            } else {
                                primary.add(key);
                            }
                        }
                    } else {
                        entry.skipField(entryTag);
                    }
                }
            }

            List<String> chosen = primary.isEmpty() ? fallbackJs : primary;
            if (!chosen.isEmpty()) {
                String newest = chosen.get(chosen.size() - 1);
                Logger.printDebug(() -> "TabletActionBar cached template: " + newest);
                return newest;
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "TabletActionBar cache lookup skipped: " + ex.getMessage());
        }
        return null;
    }

    @Nullable
    private static String getBundledCompactifyUri() {
        if (bundledCompactifySearched) {
            return bundledCompactifyUri;
        }
        try {
            Context context = Utils.getContext();
            if (context == null) {
                return null;
            }
            String[] names = context.getAssets().list(BUNDLED_TEMPLATES_FOLDER);
            if (names != null) {
                String primary = null;
                String fallbackJs = null;
                for (int i = 0; i < names.length; i++) {
                    String name = names[i];
                    if (BUNDLED_COMPACTIFY_PATTERN.matcher(name).matches()) {
                        final int hashStart = name.lastIndexOf('_');
                        if (hashStart > 0 && hashStart + 1 < name.length()) {
                            String uri = name.substring(0, hashStart) + '|' + name.substring(hashStart + 1);
                            if (name.contains(COMPACTIFY_TEMPLATE_JS_SUFFIX)) {
                                fallbackJs = uri;
                            } else {
                                primary = uri;
                                break;
                            }
                        }
                    }
                }
                bundledCompactifyUri = primary != null ? primary : fallbackJs;
                if (bundledCompactifyUri != null) {
                    String found = bundledCompactifyUri;
                    Logger.printDebug(() -> "TabletActionBar bundled template: " + found);
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "TabletActionBar bundled lookup failed: " + ex.getMessage());
        }
        bundledCompactifySearched = true;
        return bundledCompactifyUri;
    }

    private static String describeFieldNumbers(byte[] data) {
        try {
            List<RawField> raw = readFields(data);
            StringBuilder sb = new StringBuilder();
            int limit = Math.min(raw.size(), 12);
            for (int i = 0; i < limit; i++) {
                if (i > 0) sb.append(',');
                sb.append(raw.get(i).number).append(':').append(raw.get(i).wireType);
            }
            if (raw.size() > limit) {
                sb.append(",+").append(raw.size() - limit);
            }
            return sb.toString();
        } catch (IOException ex) {
            return "parse-err";
        }
    }

    // -------------------------------------------------------------------------
    // Minimal wire-format protobuf helpers (preserve all unknown fields intact)
    // -------------------------------------------------------------------------

    private static final class RawField {
        final int number;
        final int wireType;
        final long varintOrFixed;
        @Nullable
        final byte[] bytesValue;

        RawField(int number, int wireType, long varintOrFixed, @Nullable byte[] bytesValue) {
            this.number = number;
            this.wireType = wireType;
            this.varintOrFixed = varintOrFixed;
            this.bytesValue = bytesValue;
        }
    }

    private static List<RawField> readFields(byte[] data) throws IOException {
        List<RawField> result = new ArrayList<>();
        CodedInputStream input = CodedInputStream.newInstance(data);
        while (!input.isAtEnd()) {
            final int tag = input.readTag();
            if (tag == 0) {
                break;
            }
            final int number = WireFormat.getTagFieldNumber(tag);
            final int wireType = WireFormat.getTagWireType(tag);
            switch (wireType) {
                case WireFormat.WIRETYPE_VARINT:
                    result.add(new RawField(number, wireType, input.readRawVarint64(), null));
                    break;
                case WireFormat.WIRETYPE_FIXED64:
                    result.add(new RawField(number, wireType, input.readRawLittleEndian64(), null));
                    break;
                case WireFormat.WIRETYPE_LENGTH_DELIMITED:
                    result.add(new RawField(number, wireType, 0L, input.readByteArray()));
                    break;
                case WireFormat.WIRETYPE_FIXED32:
                    result.add(new RawField(number, wireType, input.readRawLittleEndian32() & 0xFFFFFFFFL, null));
                    break;
                default:
                    throw new IOException("Unsupported protobuf wire type: " + wireType);
            }
        }
        return result;
    }

    private static void writeRawField(CodedOutputStream cos, RawField field) throws IOException {
        switch (field.wireType) {
            case WireFormat.WIRETYPE_VARINT:
                cos.writeUInt64(field.number, field.varintOrFixed);
                break;
            case WireFormat.WIRETYPE_FIXED64:
                cos.writeFixed64(field.number, field.varintOrFixed);
                break;
            case WireFormat.WIRETYPE_LENGTH_DELIMITED:
                cos.writeByteArray(field.number, field.bytesValue != null ? field.bytesValue : new byte[0]);
                break;
            case WireFormat.WIRETYPE_FIXED32:
                cos.writeFixed32(field.number, (int) field.varintOrFixed);
                break;
            default:
                throw new IOException("Unsupported protobuf wire type: " + field.wireType);
        }
    }

    @Nullable
    private static byte[] findLengthDelimitedField(byte[] data, int targetFieldNumber) throws IOException {
        CodedInputStream input = CodedInputStream.newInstance(data);
        while (!input.isAtEnd()) {
            final int tag = input.readTag();
            if (tag == 0) {
                break;
            }
            if (WireFormat.getTagFieldNumber(tag) == targetFieldNumber
                    && WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                return input.readByteArray();
            }
            input.skipField(tag);
        }
        return null;
    }

    private static List<byte[]> findAllLengthDelimitedFields(byte[] data, int targetFieldNumber) throws IOException {
        List<byte[]> result = new ArrayList<>();
        CodedInputStream input = CodedInputStream.newInstance(data);
        while (!input.isAtEnd()) {
            final int tag = input.readTag();
            if (tag == 0) {
                break;
            }
            if (WireFormat.getTagFieldNumber(tag) == targetFieldNumber
                    && WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                result.add(input.readByteArray());
            } else {
                input.skipField(tag);
            }
        }
        return result;
    }

    private static byte[] replaceLengthDelimitedField(byte[] data, int targetFieldNumber, byte[] newValue)
            throws IOException {
        List<RawField> fields = readFields(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CodedOutputStream cos = CodedOutputStream.newInstance(out);
        boolean replaced = false;
        for (int i = 0; i < fields.size(); i++) {
            RawField field = fields.get(i);
            if (field.number == targetFieldNumber) {
                if (!replaced) {
                    cos.writeByteArray(targetFieldNumber, newValue);
                    replaced = true;
                }
            } else {
                writeRawField(cos, field);
            }
        }
        if (!replaced) {
            cos.writeByteArray(targetFieldNumber, newValue);
        }
        cos.flush();
        return out.toByteArray();
    }

    private static byte[] setVarintField(byte[] data, int targetFieldNumber, long newValue) throws IOException {
        List<RawField> fields = readFields(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CodedOutputStream cos = CodedOutputStream.newInstance(out);
        boolean replaced = false;
        for (int i = 0; i < fields.size(); i++) {
            RawField field = fields.get(i);
            if (field.number == targetFieldNumber) {
                if (!replaced) {
                    cos.writeUInt64(targetFieldNumber, newValue);
                    replaced = true;
                }
            } else {
                writeRawField(cos, field);
            }
        }
        if (!replaced) {
            cos.writeUInt64(targetFieldNumber, newValue);
        }
        cos.flush();
        return out.toByteArray();
    }

    private static byte[] encodeSingleLengthDelimited(int fieldNumber, byte[] value) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CodedOutputStream cos = CodedOutputStream.newInstance(out);
        cos.writeByteArray(fieldNumber, value);
        cos.flush();
        return out.toByteArray();
    }

    private static byte[] encodeSingleString(int fieldNumber, String value) throws IOException {
        return encodeSingleLengthDelimited(fieldNumber, value.getBytes(StandardCharsets.UTF_8));
    }
}
