/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.warp;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * Ordered sections shown by the 1.1.1.1 Extra screen. The rows follow the
 * app's own settings taxonomy: Connection, Account & WARP+, Managed devices,
 * Privacy & security and Updates, with a plain reset row last.
 */
final class WarpExtraMenu {

    enum Kind {
        TOGGLE,
        CUSTOM_SNI,
        TURN_OFF_ACTION,
        RESET,
    }

    static final class Row {
        final Kind kind;
        final String title;
        final String summary;
        final BoolSetting setting;

        private Row(Kind kind, String title, String summary, BoolSetting setting) {
            this.kind = kind;
            this.title = title;
            this.summary = summary;
            this.setting = setting;
        }

        static Row toggle(String title, String summary, BoolSetting setting) {
            return new Row(Kind.TOGGLE, title, summary, setting);
        }

        static Row customSni() {
            return new Row(Kind.CUSTOM_SNI, "Custom SNI",
                    "MASQUE TLS SNI hostname used by the tunnel. Opens the same editor as Advanced.",
                    null);
        }

        static Row turnOffAction() {
            return new Row(Kind.TURN_OFF_ACTION, "Turn-off action",
                    "Action applied directly when the VPN is switched off.",
                    null);
        }

        static Row reset() {
            return new Row(Kind.RESET, "Reset to defaults",
                    "Restores every switch to its default (on) and Turn-off action to "
                            + "Ask every time. Custom SNI is left unchanged.",
                    null);
        }
    }

    static final class Section {
        final String title;
        final List<Row> rows;

        private Section(String title, Row... rows) {
            this.title = title;
            this.rows = Collections.unmodifiableList(Arrays.asList(rows));
        }
    }

    private static final List<Section> SECTIONS = Collections.unmodifiableList(Arrays.asList(
            new Section("Connection",
                    Row.customSni(),
                    Row.turnOffAction()),
            new Section("Account & WARP+",
                    Row.toggle("Spoof WARP+ unlimited UI",
                            "Shows every account as WARP+ unlimited.",
                            WarpExtraSettings.SPOOF_WARP_PLUS),
                    Row.toggle("Hide upsell & referral UI",
                            "Hides WARP+ subscribe, invite, refer-friend and share promo UI.",
                            WarpExtraSettings.HIDE_UPSELL)),
            new Section("Managed devices",
                    Row.toggle("Unlock managed connection modes",
                            "Clears the managed/administrator lock fields on AppConfiguration.",
                            WarpExtraSettings.UNLOCK_CONNECTION_MODES),
                    Row.toggle("Bypass manage-devices gate",
                            "Forces all RolePermissions flags true so parent-device management stays enabled.",
                            WarpExtraSettings.BYPASS_MANAGE_DEVICES_GATE),
                    Row.toggle("Managed device posture bypass",
                            "Bypasses the tunnel-enable policy gate and reports always-on/switch-locked false.",
                            WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS)),
            new Section("Privacy & security",
                    Row.toggle("Disable SSL pinning",
                            "Bypasses OkHttp certificate pinning for TLS inspection.",
                            WarpExtraSettings.DISABLE_SSL_PINNING)),
            new Section("Updates",
                    Row.toggle("Disable update nag",
                            "Skips the Play update prompts from AppUpdateManager.",
                            WarpExtraSettings.DISABLE_UPDATE_NAG))));

    private static final Row RESET_ROW = Row.reset();

    private WarpExtraMenu() {}

    static List<Section> sections() {
        return SECTIONS;
    }

    static Row resetRow() {
        return RESET_ROW;
    }
}
