/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee

import app.roveridev.patches.shared.signature.attachBaseContextFingerprint

/** Shopee's Application class. The manifest names its generated subclass, ShopeeApplication_. */
internal const val SHOPEE_APPLICATION_CLASS = "Lcom/shopee/app/application/ShopeeApplication;"

/** ShopeeApplication.attachBaseContext(Context): the earliest point of app code, before any library starts. */
internal val ShopeeAttachBaseContextFingerprint = attachBaseContextFingerprint(SHOPEE_APPLICATION_CLASS)
