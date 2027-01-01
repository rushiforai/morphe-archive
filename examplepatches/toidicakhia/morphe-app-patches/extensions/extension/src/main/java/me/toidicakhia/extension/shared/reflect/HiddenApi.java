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
package me.toidicakhia.extension.shared.reflect;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Central entry point for LSPosed's hidden-API exemption helper. All calls fail open: if the
 * bypass library is unavailable on the running build, {@code false} is returned and reflection
 * proceeds normally.
 */
public final class HiddenApi {

    private static final AtomicBoolean ALL_EXEMPTED = new AtomicBoolean();

    private HiddenApi() {}

    /** Exempts every hidden API prefix ({@code "L"}). */
    public static boolean exemptAll() {
        if (ALL_EXEMPTED.get()) {
            return true;
        }
        boolean applied = exempt("L");
        if (applied) {
            ALL_EXEMPTED.set(true);
        }
        return applied;
    }

    /** Exempts hidden APIs matching the supplied class prefixes (for example {@code "Landroid/view/"}). */
    public static boolean exempt(String... prefixes) {
        if (prefixes == null || prefixes.length == 0) {
            return false;
        }
        try {
            Class<?> bypass = Reflect.findClass(
                    "org.lsposed.hiddenapibypass.HiddenApiBypass",
                    HiddenApi.class.getClassLoader(),
                    false);
            if (bypass == null) {
                return false;
            }
            ReflectMethod add = Reflect.findMethod(bypass, "addHiddenApiExemptions", String[].class);
            if (add == null) {
                return false;
            }
            add.invokeStatic((Object) prefixes);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
