/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.network;

import org.json.JSONObject;

/** Rewrites the JSON body of matching Shopee API responses. */
public interface ResponseFilter {

    /** Whether the filter applies to responses of this request path. */
    boolean matches(String path);

    /**
     * Edits the response in place.
     *
     * @return whether anything changed, so unchanged responses are passed on untouched.
     */
    boolean apply(String path, JSONObject json);
}
