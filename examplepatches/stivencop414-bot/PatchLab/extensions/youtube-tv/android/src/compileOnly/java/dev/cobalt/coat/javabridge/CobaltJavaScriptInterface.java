package dev.cobalt.coat.javabridge;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Compile-only stub matching YouTube for Android TV's runtime CobaltJavaScriptInterface annotation.
 * Excluded from the final DEX so the host APK's annotation class is resolved at runtime.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface CobaltJavaScriptInterface {
}
