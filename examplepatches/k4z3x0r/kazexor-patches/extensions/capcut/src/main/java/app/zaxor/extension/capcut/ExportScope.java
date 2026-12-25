/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.capcut;

final class ExportScope {
    private ExportScope() {}
    static boolean includes(String activity) {
        return "com.vega.export.edit.view.ExportActivity".equals(activity)
                || "com.vega.export.edit.view.ImageExportActivity".equals(activity);
    }
}
