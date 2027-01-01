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
package me.toidicakhia.extension.locket.privacy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketPins;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;

/**
 * "Only me" recipient. The tile is a placeholder recipient in the send state; when it is the
 * selection, the queued upload becomes Locket's own self-only post with no recipients.
 */
public final class LocketPrivateUpload {
    private static final String TAG = "LocketPrivateUpload";
    public static final String ONLY_ME = "__locket_only_me__";
    private static volatile int paddedCount = -1;

    private LocketPrivateUpload() {}

    /** Hook on the send state ({@code La5e;}): puts the "Only me" tile first. */
    public static List<?> addTile(List<?> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            return recipients;
        }
        List<Object> people = new ArrayList<>(recipients.size() + 1);
        for (Object recipient : recipients) {
            if (!ONLY_ME.equals(LocketPins.idOf(recipient))) {
                people.add(recipient);
            }
        }
        if (!LocketSettings.PRIVATE_UPLOAD.isActive() || people.isEmpty()) {
            return people;
        }
        try {
            ReflectConstructor constructor = Reflect.constructor(people.get(0).getClass(), String.class, String.class, String.class, String.class);
            people.add(0, constructor.newInstance(ONLY_ME, LocketStrings.t("locket.only_me"), "", null));
            paddedCount = people.size();
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Only me tile unavailable", error);
        }
        return people;
    }

    /** Hook on the send state: "Only me" and real people are never selected together; last tap wins. */
    public static Set<?> normalizeSelection(Set<?> selected) {
        if (selected == null || selected.size() < 2 || !selected.contains(ONLY_ME)) {
            return selected;
        }
        Object last = null;
        for (Object id : selected) {
            last = id;
        }
        if (ONLY_ME.equals(last)) {
            return Collections.singleton(ONLY_ME);
        }
        Set<Object> people = new LinkedHashSet<>(selected);
        people.remove(ONLY_ME);
        return people;
    }

    /** Hook on the send request: the placeholder is not a friend, so leave it out of the total. */
    public static Integer friendCount(Integer count) {
        return count != null && count == paddedCount ? Integer.valueOf(count - 1) : count;
    }

    private static boolean isPrivate(List<?> recipients) {
        return recipients != null && recipients.contains(ONLY_ME);
    }

    // The next three hooks run in this order on the queued upload (Ly3e;).

    public static boolean selfOnly(List<?> recipients, boolean selfOnly) {
        return selfOnly || isPrivate(recipients);
    }

    public static boolean sentToAll(List<?> recipients, boolean selfOnly, boolean sentToAll) {
        return sentToAll && !selfOnly;
    }

    public static List<?> recipients(List<?> recipients) {
        return isPrivate(recipients) ? Collections.emptyList() : recipients;
    }
}
