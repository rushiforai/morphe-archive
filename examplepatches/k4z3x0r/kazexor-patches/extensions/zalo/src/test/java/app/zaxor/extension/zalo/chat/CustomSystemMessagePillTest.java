/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.zaxor.extension.zalo.chat.CustomSystemMessagePill.AvatarMode;
import app.zaxor.extension.zalo.chat.CustomSystemMessagePill.EventType;
import app.zaxor.extension.zalo.chat.CustomSystemMessagePill.ParsedEvent;
import app.zaxor.extension.zalo.chat.CustomSystemMessagePill.PillConfig;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class CustomSystemMessagePillTest {

    @Test
    public void parsesVietnameseAndEnglishSystemEvents() {
        ParsedEvent joined = CustomSystemMessagePill.parseSystemText(
            "Minh Anh đã tham gia nhóm", "KazeXor VIP", "42 thành viên");
        assertNotNull(joined);
        assertEquals(EventType.MEMBER_JOINED, joined.type);
        assertEquals("Minh Anh", joined.actorName);
        assertEquals("42", joined.memberCount);

        ParsedEvent approved = CustomSystemMessagePill.parseSystemText(
            "Tú đã duyệt Bảo Ngọc vào nhóm", "KazeXor VIP", "");
        assertNotNull(approved);
        assertEquals(EventType.MEMBER_APPROVED, approved.type);
        assertEquals("Bảo Ngọc", approved.actorName);
        assertEquals("Tú", approved.inviterName);

        ParsedEvent left = CustomSystemMessagePill.parseSystemText(
            "Hải Đăng đã rời khỏi nhóm", "KazeXor VIP", "");
        assertNotNull(left);
        assertEquals(EventType.MEMBER_LEFT, left.type);
        assertEquals("Hải Đăng", left.actorName);

        ParsedEvent kicked = CustomSystemMessagePill.parseSystemText(
            "Admin removed Bob from the group", "Dev Team", "10 members");
        assertNotNull(kicked);
        assertEquals(EventType.MEMBER_KICKED, kicked.type);
        assertEquals("Bob", kicked.actorName);
        assertEquals("Admin", kicked.inviterName);
        assertEquals("10", kicked.memberCount);

        assertNull(CustomSystemMessagePill.parseSystemText("Hello everyone!", "Dev Team", ""));
    }

    @Test
    public void rendersPlaceholdersAndBatchNames() {
        ParsedEvent ev = new ParsedEvent(
            EventType.MEMBER_APPROVED,
            "Tú đã duyệt Minh Anh vào nhóm",
            "Minh Anh",
            "Tú",
            "KazeXor VIP",
            "99");

        String single = CustomSystemMessagePill.renderTemplate(
            "Chào {mention} gia nhập {group_name} (#{member_count}) do {inviter} duyệt!",
            ev,
            Collections.singletonList("Minh Anh"),
            true);
        assertEquals("Chào @Minh Anh gia nhập KazeXor VIP (#99) do Tú duyệt!", single);

        String batched = CustomSystemMessagePill.renderTemplate(
            "{name} vừa đổ bộ {group_name}",
            ev,
            Arrays.asList("An", "Bình", "Chi", "Dũng", "Em"),
            true);
        assertEquals("An, Bình và 3 người khác vừa đổ bộ KazeXor VIP", batched);

        String fallback = CustomSystemMessagePill.renderTemplate("", ev, Collections.singletonList("Minh Anh"), true);
        assertEquals("Tú đã duyệt Minh Anh vào nhóm", fallback);
    }

    @Test
    public void perGroupConfigOverridesDefaultWhenEnabled() {
        Context ctx = RuntimeEnvironment.getApplication();
        PillConfig defCfg = new PillConfig();
        defCfg.cornerRadiusDp = 12;
        defCfg.templates.put(EventType.MEMBER_JOINED.key, "Default: {name}");
        CustomSystemMessagePill.saveScopeConfig(ctx, "default", defCfg);

        PillConfig grpCfg = new PillConfig();
        grpCfg.overrideEnabled = false;
        grpCfg.cornerRadiusDp = 24;
        grpCfg.templates.put(EventType.MEMBER_JOINED.key, "VIP: {mention}");
        CustomSystemMessagePill.saveScopeConfig(ctx, "group_123", grpCfg);

        assertEquals(12, CustomSystemMessagePill.loadEffectiveConfig(ctx, "group_123").cornerRadiusDp);

        grpCfg.overrideEnabled = true;
        CustomSystemMessagePill.saveScopeConfig(ctx, "group_123", grpCfg);
        PillConfig effective = CustomSystemMessagePill.loadEffectiveConfig(ctx, "group_123");
        assertEquals(24, effective.cornerRadiusDp);
        assertEquals("VIP: {mention}", effective.templates.get(EventType.MEMBER_JOINED.key));
    }

    @Test
    public void processRowRendersPillAndRestoresOnRecycle() {
        Context ctx = RuntimeEnvironment.getApplication();
        ZaxorPrefs.of(ctx).edit().putBoolean(ZaxorPrefs.CUSTOM_SYSTEM_MESSAGE_PILL, true).commit();

        PillConfig cfg = new PillConfig();
        cfg.avatarMode = AvatarMode.ICON_EMOJI;
        cfg.iconText = "🎉";
        cfg.templates.put(EventType.MEMBER_JOINED.key, "Welcome {mention} to {group_name}!");
        CustomSystemMessagePill.saveScopeConfig(ctx, "default", cfg);

        LinearLayout fakeRow = new LinearLayout(ctx);
        TextView stockText = new TextView(ctx);
        stockText.setText("Minh Anh joined the group");
        fakeRow.addView(stockText);

        CustomSystemMessagePill.processRow(fakeRow, "grp_1", "KazeXor", "15 members");
        assertEquals(View.GONE, stockText.getVisibility());
        assertTrue(fakeRow.getChildCount() >= 2);

        // Simulate RecyclerView ViewHolder recycle to a normal non-system message
        stockText.setText("Ordinary chat message");
        CustomSystemMessagePill.processRow(fakeRow, "grp_1", "KazeXor", "15 members");
        assertEquals(View.VISIBLE, stockText.getVisibility());
        assertEquals(1, fakeRow.getChildCount());
    }
}
