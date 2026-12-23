/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-22.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.content.pm.PackageInfo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class DescriptionCornersTest {
    @Test
    public void onlyTheDetachedDescriptionDrawsItsOwnTopCorners() throws Exception {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        boolean previous = Settings.HIDE_SHOPPING_LINKS.get();
        try {
            byte[] joined = description(true);
            Settings.HIDE_SHOPPING_LINKS.save(false);
            assertSame(joined, AdsFilter.detachHiddenShoppingShelf(joined));

            Settings.HIDE_SHOPPING_LINKS.save(true);
            byte[] standalone = description(false);
            assertSame(standalone, AdsFilter.detachHiddenShoppingShelf(standalone));

            var root = ProtoNode.parse(AdsFilter.detachHiddenShoppingShelf(joined));
            var body = ProtoNode.message(root, 1, 168777401, 5, 413471385, 1, 1597);
            assertEquals(Long.valueOf(0), ProtoNode.field(body, 4).getVarint());
            assertEquals("Link text", ProtoNode.field(ProtoNode.message(body, 1, 1), 1).getText());
            assertEquals(Long.valueOf(7), ProtoNode.field(body, 7).getVarint());
        } finally {
            Settings.HIDE_SHOPPING_LINKS.save(previous);
        }
    }

    private static byte[] description(boolean joined) throws Exception {
        byte[] body = ProtoNode.encode(out -> {
            out.writeByteArray(1, ProtoNode.encodeMessage(1, ProtoNode.encodeString(1, "Link text")));
            out.writeBool(4, joined);
            out.writeString(5, "structured-description-body-state-id");
            out.writeInt32(7, 7);
        });
        for (int field : new int[]{1597, 1, 413471385, 5, 168777401, 1}) {
            body = ProtoNode.encodeMessage(field, body);
        }
        byte[] id = ProtoNode.encodeString(1, "description_rich_text_list.eml-js-fe|7720b8e26a1c70bf");
        return ProtoNode.concat(body, ProtoNode.encodeMessage(2, ProtoNode.encodeMessage(183314536, id)));
    }
}
