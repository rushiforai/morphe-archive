package com.facebook.react.bridge;

/**
 * Test double for the React Native {@code Arguments} class.
 * <p>
 * {@code ReactNativeAdsPatch} resolves this class by name through the class
 * loader of the patched object, so the tests need a stand-in on the test
 * classpath with the same {@code createMap} signature.
 */
public final class Arguments {
    private Arguments() {
    }

    public static WritableMap createMap() {
        return new WritableMap();
    }
}
