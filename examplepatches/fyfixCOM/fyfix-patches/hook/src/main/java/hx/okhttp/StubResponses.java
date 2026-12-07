/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package hx.okhttp;

import java.lang.reflect.Method;

import hx.util.Reflect;

/**
 * Builds an empty {@code 200 OK} response without touching the network, so a
 * blocked call never reaches the server and the caller still gets valid JSON.
 */
public final class StubResponses {

    private static final String RESPONSE_BUILDER = "okhttp3.Response$Builder";

    private static final String RESPONSE_BODY = "okhttp3.ResponseBody";

    private static final String PROTOCOL = "okhttp3.Protocol";

    private static final String REQUEST = "okhttp3.Request";

    private static final String MEDIA_TYPE = "okhttp3.MediaType";

    private static final String EMPTY_JSON = "{\"code\":0,\"data\":{}}";

    private StubResponses() {
    }

    public static Object emptyJson(ClassLoader loader, Object request) throws ReflectiveOperationException {
        Class<?> builderClass = Class.forName(RESPONSE_BUILDER, false, loader);
        Object builder = builderClass.getDeclaredConstructor().newInstance();
        Reflect.call(builder, "request", new Class<?>[] { Class.forName(REQUEST, false, loader) }, request);
        Class<?> protocol = Class.forName(PROTOCOL, false, loader);
        Reflect.call(builder, "protocol", new Class<?>[] { protocol }, protocol.getField("HTTP_1_1").get(null));
        Reflect.call(builder, "code", new Class<?>[] { int.class }, 200);
        Reflect.call(builder, "message", new Class<?>[] { String.class }, "OK");
        Reflect.call(builder, "body", new Class<?>[] { Class.forName(RESPONSE_BODY, false, loader) },
                body(loader));
        return Reflect.call(builder, "build");
    }

    private static Object body(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> bodyClass = Class.forName(RESPONSE_BODY, false, loader);
        Class<?> mediaTypeClass = Class.forName(MEDIA_TYPE, false, loader);
        Object mediaType = mediaType(mediaTypeClass);
        Object created = create(bodyClass, new Class<?>[] { String.class, mediaTypeClass }, EMPTY_JSON, mediaType);
        if (created == null) {
            created = create(bodyClass, new Class<?>[] { mediaTypeClass, String.class }, mediaType, EMPTY_JSON);
        }
        if (created == null) {
            throw new NoSuchMethodException("no usable ResponseBody.create on this okhttp build");
        }
        return created;
    }

    private static Object create(Class<?> bodyClass, Class<?>[] types, Object... args) {
        try {
            Method method = bodyClass.getMethod("create", types);
            return method.invoke(null, args);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return null;
        }
    }

    private static Object mediaType(Class<?> mediaTypeClass) {
        try {
            Method parse = mediaTypeClass.getMethod("parse", String.class);
            return parse.invoke(null, "application/json; charset=utf-8");
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return null;
        }
    }

}
