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
package me.toidicakhia.extension.proxyman;

import android.content.Context;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/** Runtime switches for the Proxyman Extra panel. Defaults mirror the standalone patches. */
public final class ProxymanExtraSettings {

    public static final BoolSetting DISABLE_TELEMETRY = new BoolSetting(
            "proxyman_extra_disable_telemetry", true, ProxymanExtraPreferences.PROVIDER)
            .desc("Blocks Firebase Analytics, Crashlytics and Sentry reporting.");

    public static final BoolSetting SKIP_ONBOARDING = new BoolSetting(
            "proxyman_extra_skip_onboarding", true, ProxymanExtraPreferences.PROVIDER)
            .desc("Opens Proxyman straight to the capture screen on first launch.");

    public static final BoolSetting HIDE_PRO_UPSELL = new BoolSetting(
            "proxyman_extra_hide_pro_upsell", true, ProxymanExtraPreferences.PROVIDER)
            .desc("Hides Proxyman PRO and Manage Subscription rows and billing error dialogs.");

    public static final BoolSetting DISABLE_AUTO_PAYWALL = new BoolSetting(
            "proxyman_extra_disable_auto_paywall", true, ProxymanExtraPreferences.PROVIDER)
            .desc("Stops the automatic Pro paywall and Black Friday sheet from appearing.");

    public static final BoolSetting HIDE_RATE_PROMPT = new BoolSetting(
            "proxyman_extra_hide_rate_prompt", true, ProxymanExtraPreferences.PROVIDER)
            .desc("Removes the \"Enjoy using Proxyman?\" rating row from More.");

    private ProxymanExtraSettings() {}

    public static void reload(Context context) {
        if (context != null) {
            ProxymanExtraPreferences.init(context);
        }
    }

    public static void reset(Context context) {
        DISABLE_TELEMETRY.set(context, true);
        SKIP_ONBOARDING.set(context, true);
        HIDE_PRO_UPSELL.set(context, true);
        DISABLE_AUTO_PAYWALL.set(context, true);
        HIDE_RATE_PROMPT.set(context, true);
        reload(context);
    }
}
