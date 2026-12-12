package dev.utaa.linimal.extension.core;

import dev.utaa.linimal.extension.BuildConfig;

/** ビルド時に埋め込んだ Linimal のバージョン情報を提供します。 */
public final class LinimalBuildInfo {
    private LinimalBuildInfo() {
    }

    /** 現在の Linimal バージョン文字列（例: {@code "0.16.0"}）。空の場合は空文字です。 */
    public static String version() {
        String value = BuildConfig.LINIMAL_VERSION;
        return value == null ? "" : value.trim();
    }
}
