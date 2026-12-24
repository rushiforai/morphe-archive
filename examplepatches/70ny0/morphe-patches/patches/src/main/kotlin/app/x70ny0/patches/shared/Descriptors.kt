package app.x70ny0.patches.shared

// Common type descriptors shared across app patches. Each is a plain compile-time constant, so a
// patch that references one compiles to the exact same smali string as an inline literal would.

internal const val STRING = "Ljava/lang/String;"
internal const val CONTEXT = "Landroid/content/Context;"
internal const val BOOLEAN = "Ljava/lang/Boolean;"
internal const val APPLICATION = "Landroid/app/Application;"
internal const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"
