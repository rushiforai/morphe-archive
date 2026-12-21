/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import com.google.protobuf.MessageLite;

import app.morphe.extension.shared.patches.components.ByteArrayFilterGroup;
import app.morphe.extension.shared.utils.Logger;

@SuppressWarnings("unused")
public final class DisableRenderNextPatch {

    /**
     * Protobuf key of the StyleSheet extension (484616221) of the element properties,
     * the stylesheet the CSS classes of the element are resolved with.
     */
    private static final ByteArrayFilterGroup STYLE_SHEET = new ByteArrayFilterGroup(
            null,
            new byte[]{(byte) 0xEA, (byte) 0x81, (byte) 0xD5, (byte) 0xB8, 0x0E}
    );

    /**
     * Protobuf key of the ClassProperties extension (503223997) of the element properties,
     * the CSS classes of the element.
     */
    private static final ByteArrayFilterGroup CLASS_PROPERTIES = new ByteArrayFilterGroup(
            null,
            new byte[]{(byte) 0xEA, (byte) 0xEB, (byte) 0xD2, (byte) 0xFF, 0x0E}
    );

    private static final byte[] EMPTY_ELEMENT = new byte[0];

    /**
     * Injection point.
     * <p>
     * Litho cannot style the elements styled with CSS: resolving their CSS classes throws an exception,
     * such as "Align items must have an identifier value", or crashes the app natively.
     * The stock app presents them with RenderNext, when the server enables it for the element.
     *
     * @return The element, if it's styled with CSS, so the RenderNext enablement check reads it.
     *         Otherwise an empty element, so the element is not RenderNext and is presented with Litho.
     */
    @Nullable
    public static byte[] getRenderNextCheckElement(@Nullable byte[] element) {
        if (element == null) {
            return null;
        }

        if (isStyledWithCss(element)) {
            Logger.printDebug(() -> "Element styled with CSS, RenderNext enablement check is kept");
            return element;
        }

        return EMPTY_ELEMENT;
    }

    /** Config-based RenderNext check, separate from the serialized element check. */
    public static boolean isRenderNextConfigEnabled(boolean enabled, Object element) {
        if (!enabled || !(element instanceof MessageLite message)) return false;
        try {
            if (isStyledWithCss(message.toByteArray())) {
                Logger.printDebug(() -> "Element styled with CSS, RenderNext config field is kept");
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "isRenderNextConfigEnabled failure", ex);
        }
        return false;
    }

    private static boolean isStyledWithCss(byte[] element) {
        return STYLE_SHEET.check(element).isFiltered() && CLASS_PROPERTIES.check(element).isFiltered();
    }
}
