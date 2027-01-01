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

/**
 * Reflection support for runtime extension hooks.
 *
 * <ul>
 *   <li>{@link me.toidicakhia.extension.shared.reflect.Reflect} loads classes and resolves
 *       cached, accessible fields, methods, constructors and enum constants.</li>
 *   <li>{@link me.toidicakhia.extension.shared.reflect.ReflectField},
 *       {@link me.toidicakhia.extension.shared.reflect.ReflectMethod} and
 *       {@link me.toidicakhia.extension.shared.reflect.ReflectConstructor} are the reusable
 *       member handles; invocation propagates target exceptions unchanged.</li>
 *   <li>{@link me.toidicakhia.extension.shared.reflect.ReflectProxy} builds dynamic proxies from
 *       a {@code ReflectMethod}-aware handler and retrieves wrapped handlers.</li>
 *   <li>{@link me.toidicakhia.extension.shared.reflect.HiddenApi} centralizes hidden-API
 *       exemption calls.</li>
 * </ul>
 */
package me.toidicakhia.extension.shared.reflect;
