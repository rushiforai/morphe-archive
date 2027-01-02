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
package me.toidicakhia.extension.wifikey;

import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiNetworkSuggestion;
import android.provider.Settings;

import java.util.ArrayList;

/**
 * API 30+ implementation kept in its own class so older runtimes never
 * resolve Settings.ACTION_WIFI_ADD_NETWORKS or WifiNetworkSuggestion.
 *
 * <p>Call with a resumed Activity: Android 14+ drops background activity
 * starts silently, so an application context would lose the prompt.
 */
public final class WiFiKeyPasswordSaverApi30 {

    private WiFiKeyPasswordSaverApi30() {
    }

    public static boolean openAddNetworkScreen(
            Context context,
            String ssid,
            String pwd,
            boolean wpa3
    ) {
        try {
            WifiNetworkSuggestion.Builder builder =
                    new WifiNetworkSuggestion.Builder().setSsid(ssid);
            if (wpa3) {
                builder.setWpa3Passphrase(pwd);
            } else {
                builder.setWpa2Passphrase(pwd);
            }
            WifiNetworkSuggestion suggestion = builder.build();
            ArrayList<WifiNetworkSuggestion> list = new ArrayList<>(1);
            list.add(suggestion);
            Intent intent = new Intent(Settings.ACTION_WIFI_ADD_NETWORKS);
            intent.putParcelableArrayListExtra(Settings.EXTRA_WIFI_NETWORK_LIST, list);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
