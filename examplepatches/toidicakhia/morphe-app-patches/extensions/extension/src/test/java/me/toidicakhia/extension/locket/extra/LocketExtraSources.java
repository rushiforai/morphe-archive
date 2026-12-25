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

package me.toidicakhia.extension.locket.extra;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Source text of the Locket Extra sheet for source-inspection tests. The sheet is split across
 * {@code LocketExtraDialog} and its helper classes; this returns them concatenated in the order
 * the code originally appeared in the single file.
 */
public final class LocketExtraSources {
    private static final String DIR = "src/main/java/me/toidicakhia/extension/locket/extra/";
    private static final String[] FILES = {
        "LocketExtraDialog.java",
        "LocketExtraToolsSections.java",
        "LocketExtraMediaSections.java",
        "LocketExtraSystemSections.java",
        "LocketExtraPickers.java",
        "LocketExtraSearch.java",
        "LocketExtraSubtitles.java",
        "LocketExtraFormat.java",
    };

    private LocketExtraSources() {
    }

    public static String readAll() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (String file : FILES) {
            sb.append(Files.readString(Path.of(DIR + file), StandardCharsets.UTF_8)).append('\n');
        }
        return sb.toString();
    }
}
